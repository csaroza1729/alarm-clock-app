package com.cdsar.alarmclock.domain.model

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Immutable bitmask representing which days of the week an AlarmGroup fires.
 *
 * Bit mapping (matches Room storage):
 *   Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64
 */
@JvmInline
value class DayPattern(val bits: Int) {

    fun contains(day: DayOfWeek): Boolean = bits and day.bit != 0

    fun isEmpty(): Boolean = bits == 0

    /** Returns the active days in Monday-first order. */
    fun toDaySet(): Set<DayOfWeek> =
        DayOfWeek.entries.filterTo(LinkedHashSet()) { contains(it) }

    /**
     * Returns the earliest date on or after [from] whose day-of-week is in this pattern.
     * Throws [IllegalArgumentException] if the pattern is empty.
     */
    fun nextOccurrence(from: LocalDate): LocalDate {
        require(!isEmpty()) { "DayPattern is empty — nextOccurrence has no answer" }
        var candidate = from
        repeat(7) {
            if (contains(candidate.dayOfWeek)) return candidate
            candidate = candidate.plusDays(1)
        }
        error("Unreachable: non-empty pattern must match within 7 days")
    }

    operator fun plus(other: DayPattern): DayPattern = DayPattern(bits or other.bits)
    operator fun minus(other: DayPattern): DayPattern = DayPattern(bits and other.bits.inv())

    companion object {
        val NONE      = DayPattern(0)
        val MONDAY    = DayPattern(1)
        val TUESDAY   = DayPattern(2)
        val WEDNESDAY = DayPattern(4)
        val THURSDAY  = DayPattern(8)
        val FRIDAY    = DayPattern(16)
        val SATURDAY  = DayPattern(32)
        val SUNDAY    = DayPattern(64)

        val WEEKDAYS  = DayPattern(1 + 2 + 4 + 8 + 16)
        val WEEKEND   = DayPattern(32 + 64)
        val EVERY_DAY = DayPattern(127)

        fun of(vararg days: DayOfWeek): DayPattern =
            days.fold(NONE) { acc, day -> acc + DayPattern(day.bit) }
    }
}

/** Maps a [DayOfWeek] to its single-bit value in the DayPattern bitmask. */
private val DayOfWeek.bit: Int get() = 1 shl (value - 1)
