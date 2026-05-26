package com.cdsar.alarmclock.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Bitmask values for [dayPattern]:
 *   Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64
 */
@Entity(tableName = "alarm_groups")
data class AlarmGroupEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val label: String,

    /** Minutes since midnight (0–1439). */
    @ColumnInfo(name = "start_time")
    val startTime: Int,

    /** Minutes since midnight (0–1439). */
    @ColumnInfo(name = "end_time")
    val endTime: Int,

    /** Gap between consecutive alarms in this group, in minutes. */
    @ColumnInfo(name = "increment_minutes")
    val incrementMinutes: Int,

    /** Day-of-week bitmask: Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64. */
    @ColumnInfo(name = "day_pattern")
    val dayPattern: Int,

    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,

    /** Bitmask of individually-enabled alarm slots; bit N set = slot N enabled. -1 = all enabled. */
    @ColumnInfo(name = "enabled_alarms_mask")
    val enabledAlarmsMask: Long = -1L,

    /**
     * Comma-separated alarm times in minutes-since-midnight that override the computed range.
     * Empty string means "derive from start/end/increment".
     */
    @ColumnInfo(name = "alarm_times_override")
    val alarmTimesOverride: String = "",

    @ColumnInfo(name = "is_single_alarm")
    val isSingleAlarm: Boolean = false,

    @ColumnInfo(name = "ringtone_uri")
    val ringtoneUri: String = "",

    /** When true, today's alarm PendingIntents are cancelled; isEnabled remains true. */
    @ColumnInfo(name = "is_snoozed_for_today")
    val isSnoozedForToday: Boolean = false,

    /** When true, a midnight AlarmManager job is pending to clear the today-snooze. */
    @ColumnInfo(name = "resume_at_midnight")
    val resumeAtMidnight: Boolean = false,
)
