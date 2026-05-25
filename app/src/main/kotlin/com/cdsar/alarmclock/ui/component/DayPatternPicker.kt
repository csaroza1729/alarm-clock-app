package com.cdsar.alarmclock.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.cdsar.alarmclock.domain.model.DayPattern
import java.time.DayOfWeek

/**
 * Row of seven [FilterChip]s representing each day of the week in
 * Sunday-first (S M T W T F S) calendar order.
 *
 * @param pattern   Current selection bitmask.
 * @param onToggle  Called with the tapped [DayOfWeek]; caller flips the bit.
 */
@Composable
fun DayPatternPicker(
    pattern: DayPattern,
    onToggle: (DayOfWeek) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        SUNDAY_FIRST.forEach { day ->
            FilterChip(
                selected = pattern.contains(day),
                onClick  = { onToggle(day) },
                label    = { Text(day.singleLetter) },
                // Full name for screen readers — the single letter is ambiguous
                // (S = Sunday or Saturday, T = Tuesday or Thursday).
                modifier = Modifier.semantics {
                    contentDescription = day.fullName
                },
            )
        }
    }
}

// ── Day ordering and display helpers ─────────────────────────────────────────

/** Days in the US-style Sunday-first grid order. */
private val SUNDAY_FIRST = listOf(
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
)

/** Single-letter chip label: S M T W T F S. */
private val DayOfWeek.singleLetter: String
    get() = name.first().uppercase()

/** Full capitalised name for accessibility (e.g. "Sunday"). */
private val DayOfWeek.fullName: String
    get() = name.lowercase().replaceFirstChar { it.uppercase() }
