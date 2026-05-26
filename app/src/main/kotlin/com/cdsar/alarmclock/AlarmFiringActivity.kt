package com.cdsar.alarmclock

import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.PendingIntent
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.cdsar.alarmclock.data.ThemeRepository
import com.cdsar.alarmclock.domain.model.SnoozedAlarm
import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository
import com.cdsar.alarmclock.scheduler.AlarmReceiver
import com.cdsar.alarmclock.ui.asAmPm
import com.cdsar.alarmclock.ui.theme.AlarmClockTheme
import com.cdsar.alarmclock.ui.theme.AppTheme
import com.cdsar.alarmclock.ui.theme.ThemeMode
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

@AndroidEntryPoint
class AlarmFiringActivity : ComponentActivity() {

    @Inject lateinit var snoozedAlarmRepository: SnoozedAlarmRepository
    @Inject lateinit var themeRepository: ThemeRepository

    private var ringtone: android.media.Ringtone? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var savedAlarmVolume: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        val timeMinutes = intent.getIntExtra(EXTRA_TIME_MINUTES, 0)
        Log.d(TAG, "onCreate timeMinutes=$timeMinutes")

        acquireWakeLock()
        receiverWakeLock?.let { if (it.isHeld) it.release() }
        receiverWakeLock = null

        if (Settings.canDrawOverlays(this)) {
            runCatching {
                val attrs = window.attributes
                attrs.type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                window.attributes = attrs
            }
        }

        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON   or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON   or
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD,
        )

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setShowWhenLocked(true)
        setTurnScreenOn(true)
        getSystemService(KeyguardManager::class.java)
            .requestDismissKeyguard(this, null)

        setAlarmVolumeFull()
        startRingtone()

        val label   = intent.getStringExtra(EXTRA_GROUP_LABEL) ?: "Alarm"
        val notifId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val groupId = intent.getLongExtra(EXTRA_GROUP_ID, -1L)

        setContent {
            val appTheme by themeRepository.currentTheme
                .collectAsStateWithLifecycle(initialValue = AppTheme.MidnightBlue)
            val themeMode by themeRepository.currentThemeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT  -> false
                ThemeMode.DARK   -> true
                ThemeMode.SYSTEM -> systemDark
            }
            val colorScheme = if (darkTheme) appTheme.darkScheme else appTheme.lightScheme

            AlarmClockTheme(colorScheme = colorScheme) {
                BackHandler(enabled = true) { }
                AlarmFiringScreen(
                    timeMinutes = timeMinutes,
                    label       = label,
                    onDismiss   = { dismiss(notifId) },
                    onSnooze    = { minutes -> snooze(minutes, timeMinutes, label, groupId, notifId) },
                )
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        stopRingtone()
        startRingtone()
        setIntent(intent)
        val timeMinutes = intent.getIntExtra(EXTRA_TIME_MINUTES, 0)
        val label       = intent.getStringExtra(EXTRA_GROUP_LABEL) ?: "Alarm"
        val notifId     = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val groupId     = intent.getLongExtra(EXTRA_GROUP_ID, -1L)
        Log.d(TAG, "onNewIntent timeMinutes=$timeMinutes")
        setContent {
            val appTheme by themeRepository.currentTheme
                .collectAsStateWithLifecycle(initialValue = AppTheme.MidnightBlue)
            val themeMode by themeRepository.currentThemeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (themeMode) {
                ThemeMode.LIGHT  -> false
                ThemeMode.DARK   -> true
                ThemeMode.SYSTEM -> systemDark
            }
            val colorScheme = if (darkTheme) appTheme.darkScheme else appTheme.lightScheme

            AlarmClockTheme(colorScheme = colorScheme) {
                BackHandler(enabled = true) { }
                AlarmFiringScreen(
                    timeMinutes = timeMinutes,
                    label       = label,
                    onDismiss   = { dismiss(notifId) },
                    onSnooze    = { minutes -> snooze(minutes, timeMinutes, label, groupId, notifId) },
                )
            }
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private fun acquireWakeLock() {
        @Suppress("DEPRECATION")
        wakeLock = getSystemService(PowerManager::class.java)
            .newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                "AlarmClock:AlarmFiring",
            )
            .also { it.acquire(10 * 60 * 1000L) }
    }

    private fun setAlarmVolumeFull() {
        val am = getSystemService(AudioManager::class.java)
        savedAlarmVolume = am.getStreamVolume(AudioManager.STREAM_ALARM)
        am.setStreamVolume(
            AudioManager.STREAM_ALARM,
            am.getStreamMaxVolume(AudioManager.STREAM_ALARM),
            /* flags= */ 0,
        )
    }

    private fun startRingtone() {
        val uriString = intent.getStringExtra(EXTRA_RINGTONE_URI)
        val uri = if (!uriString.isNullOrEmpty()) android.net.Uri.parse(uriString)
                  else RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                      ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
        ringtone = RingtoneManager.getRingtone(this, uri)?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            isLooping = true
            play()
        }
    }

    private fun dismiss(notifId: Int) {
        stopRingtone()
        restoreAlarmVolume()
        releaseWakeLock()
        if (notifId != -1) NotificationManagerCompat.from(this).cancel(notifId)
        finish()
    }

    private fun snooze(
        durationMinutes: Int,
        originalTimeMinutes: Int,
        label: String,
        groupId: Long,
        notifId: Int,
        ringtoneUri: String = intent.getStringExtra(EXTRA_RINGTONE_URI) ?: "",
    ) {
        stopRingtone()
        restoreAlarmVolume()
        if (notifId != -1) NotificationManagerCompat.from(this).cancel(notifId)

        val snoozeUntilMillis = System.currentTimeMillis() + durationMinutes * 60_000L
        val requestCode = (snoozeUntilMillis / 1000).toInt()

        lifecycleScope.launch {
            val snoozeRecord = SnoozedAlarm(
                originalAlarmTimeMinutes = originalTimeMinutes,
                snoozeUntilMillis        = snoozeUntilMillis,
                groupId                  = groupId.takeIf { it != -1L },
                label                    = label,
                requestCode              = requestCode,
            )
            val savedId = snoozedAlarmRepository.save(snoozeRecord)

            val pi = PendingIntent.getBroadcast(
                this@AlarmFiringActivity,
                requestCode,
                Intent(this@AlarmFiringActivity, AlarmReceiver::class.java).apply {
                    putExtra(AlarmReceiver.EXTRA_GROUP_ID, groupId)
                    putExtra(AlarmReceiver.EXTRA_GROUP_LABEL, label)
                    putExtra(AlarmReceiver.EXTRA_TIME_MINUTES, originalTimeMinutes)
                    putExtra(AlarmReceiver.EXTRA_REQUEST_CODE, requestCode)
                    putExtra(AlarmReceiver.EXTRA_TRIGGER_MILLIS, snoozeUntilMillis)
                    putExtra(AlarmReceiver.EXTRA_IS_SNOOZE, true)
                    putExtra(AlarmReceiver.EXTRA_SNOOZE_ID, savedId)
                    putExtra(AlarmReceiver.EXTRA_RINGTONE_URI, ringtoneUri)
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            getSystemService(AlarmManager::class.java)
                .setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, snoozeUntilMillis, pi)
        }

        releaseWakeLock()
        finish()
    }

    private fun stopRingtone() {
        ringtone?.stop()
        ringtone = null
    }

    private fun restoreAlarmVolume() {
        if (savedAlarmVolume >= 0) {
            getSystemService(AudioManager::class.java)
                .setStreamVolume(AudioManager.STREAM_ALARM, savedAlarmVolume, /* flags= */ 0)
            savedAlarmVolume = -1
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let { if (it.isHeld) it.release() }
        wakeLock = null
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRingtone()
        releaseWakeLock()
    }

    companion object {
        const val EXTRA_TIME_MINUTES    = "extra_time_minutes"
        const val EXTRA_GROUP_LABEL     = "extra_group_label"
        const val EXTRA_GROUP_ID        = "extra_group_id"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
        const val EXTRA_RINGTONE_URI    = "extra_ringtone_uri"

        private const val TAG = "AlarmFiringActivity"

        @Volatile var receiverWakeLock: PowerManager.WakeLock? = null
    }
}

// ── Full-screen alarm UI ──────────────────────────────────────────────────────

@Composable
private fun AlarmFiringScreen(
    timeMinutes: Int,
    label: String,
    onDismiss: () -> Unit,
    onSnooze: (Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color    = MaterialTheme.colorScheme.primary,
    ) {
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text  = label,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary,
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text       = LocalTime.of(timeMinutes / 60, timeMinutes % 60).asAmPm(),
                style      = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold,
                color      = MaterialTheme.colorScheme.onPrimary,
            )

            Spacer(Modifier.height(48.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(5, 10, 15).forEach { minutes ->
                    FilledTonalButton(
                        onClick  = { onSnooze(minutes) },
                        modifier = Modifier.weight(1f),
                        colors   = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    ) {
                        Text("${minutes}m")
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick  = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor   = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Text(
                    text  = "Dismiss",
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}
