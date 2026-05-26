package com.cdsar.alarmclock.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri
import com.cdsar.alarmclock.domain.model.AlarmGroup
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.DayOfWeek
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

class AlarmSchedulerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AlarmScheduler {

    private val alarmManager: AlarmManager =
        context.getSystemService(AlarmManager::class.java)

    override fun canScheduleExactAlarms(): Boolean =
        alarmManager.canScheduleExactAlarms()

    override fun openExactAlarmSettings() {
        context.startActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = "package:${context.packageName}".toUri()
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    override fun schedule(group: AlarmGroup) {
        if (!group.isEnabled || !canScheduleExactAlarms()) return

        val now = ZonedDateTime.now()
        val today = now.dayOfWeek
        val times = group.computeAlarmMinutes()

        // Warn if this group would produce a suspiciously large number of PendingIntents.
        // Android enforces a per-app cap of ~500; a single group with many days × many
        // alarms can approach that limit quickly.
        val totalAlarms = times.size * group.dayPattern.toDaySet().size
        check(totalAlarms <= MAX_ALARMS_PER_GROUP) {
            "Group '${group.label}' would schedule $totalAlarms alarms (max $MAX_ALARMS_PER_GROUP). " +
                "Reduce the time range or increase the increment."
        }

        group.dayPattern.toDaySet().forEach { day ->
            // Skip today when the group is snoozed-for-today; midnight reset will reschedule.
            if (group.isSnoozedForToday && day == today) return@forEach
            times.forEachIndexed { index, timeMinutes ->
                if (!group.isAlarmEnabled(index)) return@forEachIndexed
                val triggerMillis = nextTriggerMillis(day, timeMinutes, now)
                val code = requestCode(group.id, timeMinutes, day)
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerMillis,
                    buildPendingIntent(group.id, group.label, timeMinutes, index, day, code, triggerMillis, group.ringtoneUri),
                )
            }
        }
    }

    override fun cancel(group: AlarmGroup) {
        // Cancel ALL slots regardless of per-alarm enabled state so that previously-
        // scheduled alarms are cleaned up even if they were later individually disabled.
        group.dayPattern.toDaySet().forEach { day ->
            group.computeAlarmMinutes().forEach { timeMinutes ->
                val code = requestCode(group.id, timeMinutes, day)
                val pi = PendingIntent.getBroadcast(
                    context, code,
                    Intent(context, AlarmReceiver::class.java),
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                )
                pi?.let { alarmManager.cancel(it) }
            }
        }
    }

    override fun rescheduleAll(groups: List<AlarmGroup>) {
        groups.forEach { cancel(it) }
        groups.filter { it.isEnabled }.forEach { schedule(it) }
    }

    override fun cancelForToday(group: AlarmGroup) {
        val today = ZonedDateTime.now().dayOfWeek
        if (!group.dayPattern.toDaySet().contains(today)) return
        group.computeAlarmMinutes().forEach { timeMinutes ->
            val code = requestCode(group.id, timeMinutes, today)
            val pi = PendingIntent.getBroadcast(
                context, code,
                Intent(context, AlarmReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            pi?.let { alarmManager.cancel(it) }
        }
    }

    override fun scheduleMidnightReset(groupId: Long) {
        val now = ZonedDateTime.now()
        val midnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
        val triggerMillis = midnight.toInstant().toEpochMilli()
        val pi = PendingIntent.getBroadcast(
            context,
            midnightRequestCode(groupId),
            Intent(context, MidnightResetReceiver::class.java).apply {
                putExtra(MidnightResetReceiver.EXTRA_GROUP_ID, groupId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pi)
    }

    override fun cancelMidnightReset(groupId: Long) {
        val pi = PendingIntent.getBroadcast(
            context,
            midnightRequestCode(groupId),
            Intent(context, MidnightResetReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        pi?.let { alarmManager.cancel(it) }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun buildPendingIntent(
        groupId: Long,
        groupLabel: String,
        timeMinutes: Int,
        alarmIndex: Int,
        day: DayOfWeek,
        code: Int,
        triggerMillis: Long,
        ringtoneUri: String = "",
    ): PendingIntent = PendingIntent.getBroadcast(
        context, code,
        Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_GROUP_ID, groupId)
            putExtra(AlarmReceiver.EXTRA_GROUP_LABEL, groupLabel)
            putExtra(AlarmReceiver.EXTRA_TIME_MINUTES, timeMinutes)
            putExtra(AlarmReceiver.EXTRA_ALARM_INDEX, alarmIndex)
            putExtra(AlarmReceiver.EXTRA_DAY_OF_WEEK, day.value)
            putExtra(AlarmReceiver.EXTRA_REQUEST_CODE, code)
            putExtra(AlarmReceiver.EXTRA_TRIGGER_MILLIS, triggerMillis)
            putExtra(AlarmReceiver.EXTRA_RINGTONE_URI, ringtoneUri)
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun nextTriggerMillis(day: DayOfWeek, timeMinutes: Int, now: ZonedDateTime): Long {
        var trigger = now
            .with(TemporalAdjusters.nextOrSame(day))
            .withHour(timeMinutes / 60)
            .withMinute(timeMinutes % 60)
            .withSecond(0)
            .withNano(0)
        if (!trigger.isAfter(now)) trigger = trigger.plusWeeks(1)
        return trigger.toInstant().toEpochMilli()
    }

    companion object {
        // Per-group cap: 7 days × 10 alarms/day = 70 max, leaving ample room
        // for multiple groups under the OS-wide ~500 PendingIntent limit.
        const val MAX_ALARMS_PER_GROUP = 70
    }
}

// ── Package-internal helpers (shared with AlarmReceiver) ─────────────────────

/**
 * Stable Int request code for the (groupId, timeMinutes, day) triple.
 * Using day-of-week (not the concrete date) keeps the code identical across
 * weekly re-schedules, so each slot's PendingIntent naturally replaces itself.
 */
internal fun requestCode(groupId: Long, timeMinutes: Int, day: DayOfWeek): Int {
    var h = groupId.hashCode()
    h = 31 * h + timeMinutes
    h = 31 * h + day.value
    return h
}

/**
 * Request code for the midnight-reset PendingIntent for a given group.
 * MidnightResetReceiver is a different component from AlarmReceiver, so
 * these codes only need to be unique within MidnightResetReceiver's namespace.
 */
internal fun midnightRequestCode(groupId: Long): Int = groupId.toInt()
