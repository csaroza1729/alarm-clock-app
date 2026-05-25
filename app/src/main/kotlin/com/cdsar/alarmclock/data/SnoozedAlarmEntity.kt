package com.cdsar.alarmclock.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cdsar.alarmclock.domain.model.SnoozedAlarm

@Entity(tableName = "snoozed_alarms")
data class SnoozedAlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "original_alarm_time_minutes") val originalAlarmTimeMinutes: Int,
    @ColumnInfo(name = "snooze_until_millis") val snoozeUntilMillis: Long,
    @ColumnInfo(name = "group_id") val groupId: Long?,
    @ColumnInfo(name = "label") val label: String,
    @ColumnInfo(name = "request_code") val requestCode: Int,
)

internal fun SnoozedAlarmEntity.toDomain() = SnoozedAlarm(
    id                       = id,
    originalAlarmTimeMinutes = originalAlarmTimeMinutes,
    snoozeUntilMillis        = snoozeUntilMillis,
    groupId                  = groupId,
    label                    = label,
    requestCode              = requestCode,
)

internal fun SnoozedAlarm.toEntity() = SnoozedAlarmEntity(
    id                       = id,
    originalAlarmTimeMinutes = originalAlarmTimeMinutes,
    snoozeUntilMillis        = snoozeUntilMillis,
    groupId                  = groupId,
    label                    = label,
    requestCode              = requestCode,
)
