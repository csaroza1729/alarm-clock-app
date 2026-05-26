package com.cdsar.alarmclock.domain.model

import java.time.LocalTime

/**
 * Domain model for a group of equally-spaced alarms that fire on specific days.
 *
 * All alarms in the group share the same [dayPattern]. Alarms fire at
 * [startTime], [startTime] + [incrementMinutes], …, up to and including [endTime].
 *
 * [enabledAlarmsMask]: bit N set means the alarm at index N is enabled.
 * Default -1L (all 64 bits set) = every alarm slot enabled.
 *
 * [id] == 0L means the group has not yet been persisted.
 */
data class AlarmGroup(
    val id: Long = 0L,
    val label: String,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val incrementMinutes: Int,
    val dayPattern: DayPattern,
    val isEnabled: Boolean = true,
    val enabledAlarmsMask: Long = -1L,
    /**
     * When non-empty, these are the exact alarm times (minutes-since-midnight) to
     * schedule, overriding the range derived from [startTime]/[endTime]/[incrementMinutes].
     * Set during the create-flow preview so per-alarm time edits are persisted.
     */
    val alarmTimesOverride: List<Int> = emptyList(),
    /** True for alarms created via the "Single Alarm" flow (one time slot, optional label). */
    val isSingleAlarm: Boolean = false,
    /** URI string of the ringtone to play; empty means use the system default alarm sound. */
    val ringtoneUri: String = "",
    /** True when today's PendingIntents are cancelled but the group remains enabled. */
    val isSnoozedForToday: Boolean = false,
    /** True when a midnight AlarmManager job is scheduled to clear [isSnoozedForToday]. */
    val resumeAtMidnight: Boolean = false,
) {
    /**
     * Returns the alarm times (minutes-since-midnight) for this group.
     * Uses [alarmTimesOverride] when set; otherwise derives from the range.
     */
    fun computeAlarmMinutes(): List<Int> =
        if (alarmTimesOverride.isNotEmpty()) alarmTimesOverride
        else {
            val start = startTime.hour * 60 + startTime.minute
            val end   = endTime.hour * 60 + endTime.minute
            (start..end step incrementMinutes).toList()
        }

    fun isAlarmEnabled(index: Int): Boolean =
        enabledAlarmsMask and (1L shl index) != 0L

    fun withAlarmToggled(index: Int): AlarmGroup =
        copy(enabledAlarmsMask = enabledAlarmsMask xor (1L shl index))
}
