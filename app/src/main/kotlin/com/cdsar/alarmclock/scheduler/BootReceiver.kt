package com.cdsar.alarmclock.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var repository: AlarmGroupRepository
    @Inject lateinit var scheduler: AlarmScheduler

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val result = goAsync()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            try {
                // All AlarmManager PendingIntents are cleared on reboot; rebuild from DB.
                // first() takes a single snapshot and cancels the Flow collection.
                val allGroups = repository.observeAll().first()
                allGroups.forEach { group ->
                    if (group.resumeAtMidnight) {
                        // Today-snooze was active at reboot: re-arm just the midnight job.
                        scheduler.scheduleMidnightReset(group.id)
                    } else {
                        scheduler.cancel(group)
                        if (group.isEnabled) scheduler.schedule(group)
                    }
                }
            } finally {
                result.finish()
                scope.cancel()
            }
        }
    }
}
