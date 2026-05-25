package com.cdsar.alarmclock

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val manager: NotificationManagerCompat = NotificationManagerCompat.from(context)

    /**
     * Creates the alarm notification channel. Safe to call multiple times —
     * Android ignores the call if a channel with the same ID already exists.
     * Call once from [AlarmClockApplication.onCreate].
     */
    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Fired when a scheduled alarm time is reached"
            enableLights(true)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    /**
     * Posts a full-screen alarm notification that launches [AlarmFiringActivity].
     * On a locked or sleeping device the system promotes the fullScreenIntent and
     * launches the activity directly. On an unlocked device it appears as a
     * heads-up notification that the user can tap to open the activity.
     *
     * Silently no-ops when [hasPermission] returns false.
     */
    fun postAlarmNotification(
        notifId: Int,
        label: String,
        timeMinutes: Int,
        groupId: Long = -1L,
        ringtoneUri: String = "",
    ) {
        if (!hasPermission()) return

        val activityIntent = Intent(context, AlarmFiringActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_USER_ACTION)
            putExtra(AlarmFiringActivity.EXTRA_TIME_MINUTES, timeMinutes)
            putExtra(AlarmFiringActivity.EXTRA_GROUP_LABEL, label)
            putExtra(AlarmFiringActivity.EXTRA_GROUP_ID, groupId)
            putExtra(AlarmFiringActivity.EXTRA_NOTIFICATION_ID, notifId)
            putExtra(AlarmFiringActivity.EXTRA_RINGTONE_URI, ringtoneUri)
        }
        val fullScreenPi = PendingIntent.getActivity(
            context, notifId, activityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(label)
            .setContentText("%02d:%02d".format(timeMinutes / 60, timeMinutes % 60))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setFullScreenIntent(fullScreenPi, /* highPriority= */ true)
            .setOngoing(true)
            .setAutoCancel(false)
            .build()

        manager.notify(notifId, notification)
    }

    /**
     * Returns true when the app is allowed to post notifications.
     * On API 32 and below the permission is implicitly granted.
     */
    fun hasPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else true

    companion object {
        const val CHANNEL_ID   = "alarm_clock_channel"
        const val CHANNEL_NAME = "Alarm Clock"
    }
}
