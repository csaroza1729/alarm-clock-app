package com.cdsar.alarmclock.scheduler

import com.cdsar.alarmclock.domain.model.AlarmGroup

interface AlarmScheduler {

    /** True when the OS grants exact-alarm permission to this app. */
    fun canScheduleExactAlarms(): Boolean

    /**
     * Opens the system exact-alarm permission settings screen.
     * Call this when [canScheduleExactAlarms] returns false.
     */
    fun openExactAlarmSettings()

    /**
     * Schedules one PendingIntent per (day, time) slot in [group] for the next
     * weekly occurrence of each slot.  No-ops silently when [canScheduleExactAlarms]
     * is false or the group is disabled — callers should check first and redirect
     * via [openExactAlarmSettings] when needed.
     */
    fun schedule(group: AlarmGroup)

    /** Cancels every outstanding PendingIntent that belongs to [group]. */
    fun cancel(group: AlarmGroup)

    /**
     * Cancels then re-schedules every enabled group in [groups].
     * Used by [BootReceiver] after a device reboot.
     */
    fun rescheduleAll(groups: List<AlarmGroup>)

    /** Cancels only today's PendingIntents for [group]; leaves other days intact. */
    fun cancelForToday(group: AlarmGroup)

    /** Schedules an exact AlarmManager job to fire at midnight and clear the today-snooze. */
    fun scheduleMidnightReset(groupId: Long)

    /** Cancels the pending midnight-reset job for [groupId] if one exists. */
    fun cancelMidnightReset(groupId: Long)
}
