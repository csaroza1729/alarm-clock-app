package com.cdsar.alarmclock.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import com.cdsar.alarmclock.AlarmFiringActivity
import com.cdsar.alarmclock.NotificationHelper
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject lateinit var repository: AlarmGroupRepository
    @Inject lateinit var snoozedAlarmRepository: SnoozedAlarmRepository
    @Inject lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val groupId     = intent.getLongExtra(EXTRA_GROUP_ID, -1L)
        val timeMinutes = intent.getIntExtra(EXTRA_TIME_MINUTES, -1)
        Log.d(TAG, "onReceive groupId=$groupId timeMinutes=$timeMinutes")

        @Suppress("DEPRECATION")
        val wl = context.getSystemService(PowerManager::class.java)
            .newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
                WAKE_LOCK_TAG,
            )
        wl.acquire(60_000L)
        AlarmFiringActivity.receiverWakeLock = wl

        val result = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                handle(context, intent)
            } finally {
                result.finish()
                scope.cancel()
            }
        }
    }

    private suspend fun handle(context: Context, intent: Intent) {
        val groupId         = intent.getLongExtra(EXTRA_GROUP_ID, -1L)
        val label           = intent.getStringExtra(EXTRA_GROUP_LABEL) ?: return
        val timeMinutes     = intent.getIntExtra(EXTRA_TIME_MINUTES, -1)
        val alarmIndex      = intent.getIntExtra(EXTRA_ALARM_INDEX, -1)
        val code            = intent.getIntExtra(EXTRA_REQUEST_CODE, -1)
        val originalTrigger = intent.getLongExtra(EXTRA_TRIGGER_MILLIS, System.currentTimeMillis())
        val isSnooze        = intent.getBooleanExtra(EXTRA_IS_SNOOZE, false)
        val snoozeId        = intent.getLongExtra(EXTRA_SNOOZE_ID, -1L)
        val ringtoneUri     = intent.getStringExtra(EXTRA_RINGTONE_URI) ?: ""

        if (timeMinutes == -1 || code == -1) return

        notificationHelper.postAlarmNotification(
            notifId     = code,
            label       = label,
            timeMinutes = timeMinutes,
            groupId     = groupId,
            ringtoneUri = ringtoneUri,
        )

        // Clean up the snoozed alarm record now that it has fired.
        if (isSnooze && snoozeId != -1L) {
            snoozedAlarmRepository.deleteById(snoozeId)
            return // snooze alarms don't reschedule weekly
        }

        if (groupId == -1L) return
        val group = repository.getById(groupId) ?: return
        if (!group.isEnabled) return
        if (alarmIndex >= 0 && !group.isAlarmEnabled(alarmIndex)) return

        val nextTrigger = originalTrigger + WEEK_MILLIS
        val pi = PendingIntent.getBroadcast(
            context, code,
            Intent(context, AlarmReceiver::class.java).apply {
                putExtras(intent.extras!!)
                putExtra(EXTRA_TRIGGER_MILLIS, nextTrigger)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        context.getSystemService(AlarmManager::class.java)
            .setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTrigger, pi)
    }

    companion object {
        const val EXTRA_GROUP_ID       = "extra_group_id"
        const val EXTRA_GROUP_LABEL    = "extra_group_label"
        const val EXTRA_TIME_MINUTES   = "extra_time_minutes"
        const val EXTRA_ALARM_INDEX    = "extra_alarm_index"
        const val EXTRA_DAY_OF_WEEK    = "extra_day_of_week"
        const val EXTRA_REQUEST_CODE   = "extra_request_code"
        const val EXTRA_TRIGGER_MILLIS = "extra_trigger_millis"
        const val EXTRA_IS_SNOOZE      = "extra_is_snooze"
        const val EXTRA_SNOOZE_ID      = "extra_snooze_id"
        const val EXTRA_RINGTONE_URI   = "extra_ringtone_uri"

        private const val TAG           = "AlarmReceiver"
        private const val WAKE_LOCK_TAG = "AlarmClock:ReceiverWake"
        private const val WEEK_MILLIS   = 7L * 24 * 60 * 60 * 1000
    }
}
