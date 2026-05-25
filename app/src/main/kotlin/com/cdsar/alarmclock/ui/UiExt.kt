package com.cdsar.alarmclock.ui

import com.cdsar.alarmclock.domain.model.DayPattern
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val AMPM_FORMATTER = DateTimeFormatter.ofPattern("h:mm a")

/** Formats a [LocalTime] as 12-hour AM/PM, e.g. "7:05 AM", "12:30 PM". */
internal fun LocalTime.asAmPm(): String = format(AMPM_FORMATTER)

internal fun DayPattern.displayLabel(): String = when (this) {
    DayPattern.EVERY_DAY -> "Every day"
    DayPattern.WEEKDAYS  -> "Weekdays"
    DayPattern.WEEKEND   -> "Weekend"
    else -> toDaySet().joinToString(" ") { it.shortName() }
}

internal fun DayOfWeek.shortName(): String =
    name.take(3).lowercase().replaceFirstChar { it.uppercase() }
