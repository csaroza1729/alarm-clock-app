package com.cdsar.alarmclock.domain.model

data class SnoozedAlarm(
    val id: Long = 0,
    val originalAlarmTimeMinutes: Int,
    val snoozeUntilMillis: Long,
    val groupId: Long?,
    val label: String,
    val requestCode: Int,
)
