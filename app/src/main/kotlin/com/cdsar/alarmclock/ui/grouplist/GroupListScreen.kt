package com.cdsar.alarmclock.ui.grouplist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.ui.asAmPm
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

// Sunday-first display order with 2-letter abbreviations.
private val DAY_ORDER = listOf(
    DayOfWeek.SUNDAY    to "Su",
    DayOfWeek.MONDAY    to "Mo",
    DayOfWeek.TUESDAY   to "Tu",
    DayOfWeek.WEDNESDAY to "We",
    DayOfWeek.THURSDAY  to "Th",
    DayOfWeek.FRIDAY    to "Fr",
    DayOfWeek.SATURDAY  to "Sa",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupListScreen(
    onCreateGroup: () -> Unit,
    onCreateSingleAlarm: () -> Unit,
    onGroupClick: (Long) -> Unit,
    viewModel: GroupListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var pendingDeleteGroup by remember { mutableStateOf<AlarmGroup?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    uiState.errorMessage?.let { msg ->
        LaunchedEffect(msg) { viewModel.clearError() }
    }

    // ── "Add alarm" type chooser ──────────────────────────────────────────────
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Alarm") },
            text  = { Text("What kind of alarm would you like to add?") },
            confirmButton = {
                TextButton(onClick = { showAddDialog = false; onCreateGroup() }) {
                    Text("Alarm Group")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; onCreateSingleAlarm() }) {
                    Text("Single Alarm")
                }
            },
        )
    }

    // ── Delete confirmation ───────────────────────────────────────────────────
    pendingDeleteGroup?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteGroup = null },
            title = { Text("Delete \"${target.label.ifBlank { target.startTime.asAmPm() }}\"?") },
            text  = { Text("All scheduled alarms in this group will be cancelled.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGroup(target)
                    pendingDeleteGroup = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteGroup = null }) { Text("Cancel") }
            },
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Alarms") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add alarm")
            }
        },
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.items.isEmpty() -> {
                EmptyState(
                    onAddAlarm = { showAddDialog = true },
                    modifier   = Modifier
                        .fillMaxSize()
                        .padding(padding),
                )
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(padding),
                ) {
                    uiState.nextAlarm?.let { next ->
                        item(key = "next_alarm") {
                            NextAlarmCard(next = next)
                        }
                    }
                    items(uiState.items, key = { it.group.id }) { item ->
                        if (item.isSingleAlarm) {
                            SingleAlarmCard(
                                item             = item,
                                onToggleGroup    = { viewModel.toggleGroup(item.group.id) },
                                onDelete         = { pendingDeleteGroup = item.group },
                                onTap            = { onGroupClick(item.group.id) },
                                onCancelSnooze   = { viewModel.cancelSnooze(item.group.id) },
                            )
                        } else {
                            GroupCard(
                                item             = item,
                                onToggleGroup    = { viewModel.toggleGroup(item.group.id) },
                                onToggleAlarm    = { idx -> viewModel.toggleSingleAlarmSlot(item.group.id, idx) },
                                onDelete         = { pendingDeleteGroup = item.group },
                                onTap            = { onGroupClick(item.group.id) },
                                onCancelSnooze   = { viewModel.cancelSnooze(item.group.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Next alarm card ───────────────────────────────────────────────────────────

@Composable
private fun NextAlarmCard(next: NextAlarmUiState, modifier: Modifier = Modifier) {
    val time = LocalTime.of(next.timeMinutes / 60, next.timeMinutes % 60)
    val relativeText = remember(next.triggerMillis) { formatRelativeTime(next.triggerMillis) }

    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                text  = "Next alarm",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Text(
                    text  = time.asAmPm(),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text  = relativeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (next.label.isNotBlank()) {
                Text(
                    text  = next.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun formatRelativeTime(triggerMillis: Long): String {
    val now  = System.currentTimeMillis()
    val diff = triggerMillis - now
    if (diff <= 0) return "Now"
    val minutes = (diff / 60_000).toInt()
    if (minutes < 60) return "in ${minutes}m"
    val hours = minutes / 60
    val mins  = minutes % 60
    if (hours < 24) return if (mins == 0) "in ${hours}h" else "in ${hours}h ${mins}m"

    // Check if it's "tomorrow"
    val triggerDate = Instant.ofEpochMilli(triggerMillis)
        .atZone(ZoneId.systemDefault()).toLocalDate()
    val today = ZonedDateTime.now().toLocalDate()
    return when {
        triggerDate == today.plusDays(1) -> "Tomorrow"
        else -> triggerDate.dayOfWeek.name.take(3).lowercase()
            .replaceFirstChar { it.uppercase() }
    }
}

// ── Day chip row ──────────────────────────────────────────────────────────────

@Composable
private fun DayChipRow(pattern: DayPattern, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        when (pattern) {
            DayPattern.EVERY_DAY -> LabelChip("Every day")
            DayPattern.WEEKDAYS  -> LabelChip("Weekdays")
            DayPattern.WEEKEND   -> LabelChip("Weekend")
            else -> DAY_ORDER.forEach { (day, abbr) ->
                DayBubble(label = abbr, active = pattern.contains(day))
            }
        }
    }
}

@Composable
private fun LabelChip(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun DayBubble(label: String, active: Boolean) {
    Surface(
        shape = CircleShape,
        color = if (active) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (active) MaterialTheme.colorScheme.onPrimary
                       else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(26.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            )
        }
    }
}

// ── Snooze badge ──────────────────────────────────────────────────────────────

@Composable
private fun SnoozeBadge(onCancel: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape        = RoundedCornerShape(50),
        color        = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier     = modifier,
    ) {
        Row(
            modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Snoozed", style = MaterialTheme.typography.labelSmall)
            Icon(
                imageVector        = Icons.Default.Close,
                contentDescription = "Cancel snooze",
                modifier           = Modifier
                    .size(16.dp)
                    .padding(start = 2.dp)
                    .clickable { onCancel() },
            )
        }
    }
}

// ── Single alarm card ─────────────────────────────────────────────────────────

@Composable
private fun SingleAlarmCard(
    item: GroupListItemUiState,
    onToggleGroup: () -> Unit,
    onDelete: () -> Unit,
    onTap: () -> Unit,
    onCancelSnooze: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val group = item.group
    ElevatedCard(
        onClick  = onTap,
        modifier = modifier.fillMaxWidth().alpha(if (group.isEnabled) 1f else 0.5f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = group.startTime.asAmPm(),
                    style = MaterialTheme.typography.headlineMedium,
                )
                if (group.label.isNotBlank()) {
                    Text(
                        text  = group.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DayChipRow(pattern = group.dayPattern)
                    if (item.hasSnoozedAlarm) {
                        SnoozeBadge(onCancel = onCancelSnooze)
                    }
                }
            }
            Switch(checked = group.isEnabled, onCheckedChange = { onToggleGroup() })
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector        = Icons.Default.Delete,
                    contentDescription = "Delete alarm",
                    tint               = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

// ── Group card with collapsible alarm list ────────────────────────────────────

@Composable
private fun GroupCard(
    item: GroupListItemUiState,
    onToggleGroup: () -> Unit,
    onToggleAlarm: (Int) -> Unit,
    onDelete: () -> Unit,
    onTap: () -> Unit,
    onCancelSnooze: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val group = item.group
    var expanded by remember { mutableStateOf(true) }
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label       = "chevron",
    )

    ElevatedCard(
        onClick  = onTap,
        modifier = modifier.fillMaxWidth().alpha(if (group.isEnabled) 1f else 0.5f),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // ── Header row ────────────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text  = group.label,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DayChipRow(pattern = group.dayPattern)
                        if (item.hasSnoozedAlarm) {
                            SnoozeBadge(onCancel = onCancelSnooze)
                        }
                    }
                }
                Switch(checked = group.isEnabled, onCheckedChange = { onToggleGroup() })
                if (item.alarms.isNotEmpty()) {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector        = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse alarms" else "Expand alarms",
                            modifier           = Modifier.rotate(chevronAngle),
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector        = Icons.Default.Delete,
                        contentDescription = "Delete ${group.label}",
                        tint               = MaterialTheme.colorScheme.error,
                    )
                }
            }

            // ── Collapsible alarm list ────────────────────────────────────────
            AnimatedVisibility(visible = expanded && item.alarms.isNotEmpty()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    item.alarms.forEachIndexed { index, alarm ->
                        AlarmTimeRow(
                            alarm        = alarm,
                            groupEnabled = group.isEnabled,
                            onToggle     = { onToggleAlarm(alarm.index) },
                        )
                        if (index < item.alarms.lastIndex) {
                            HorizontalDivider(
                                modifier  = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color     = MaterialTheme.colorScheme.outlineVariant
                                                .copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Individual alarm time row ─────────────────────────────────────────────────

@Composable
private fun AlarmTimeRow(
    alarm: AlarmRowUiState,
    groupEnabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val time    = LocalTime.of(alarm.timeMinutes / 60, alarm.timeMinutes % 60)
    val enabled = groupEnabled && alarm.isEnabled
    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Text(
            text  = time.asAmPm(),
            style = MaterialTheme.typography.bodyLarge,
        )
        Switch(
            checked         = alarm.isEnabled,
            onCheckedChange = { onToggle() },
            enabled         = groupEnabled,
        )
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(
    onAddAlarm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier            = modifier.padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AlarmClockIllustration()

        Spacer(Modifier.height(28.dp))

        Text(
            text      = "No alarms set",
            style     = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text      = "Tap the button below or the + above to add your first alarm.",
            style     = MaterialTheme.typography.bodyMedium,
            color     = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(36.dp))

        Button(
            onClick  = onAddAlarm,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector        = Icons.Default.Add,
                contentDescription = null,
                modifier           = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text("Add your first alarm")
        }
    }
}

// ── Alarm clock illustration (Canvas) ────────────────────────────────────────
//
// Draws a simple alarm clock: circular body with two bells on top, hour hand
// pointing to 7 and minute hand at 12, plus two rounded feet at the bottom.

@Composable
private fun AlarmClockIllustration(modifier: Modifier = Modifier) {
    val primary   = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.primaryContainer

    Canvas(modifier = modifier.size(148.dp)) {
        val cx = size.width / 2f
        // Push the clock body down slightly so the bell bumps on top don't clip.
        val cy          = size.height * 0.56f
        val bodyRadius  = size.width * 0.32f
        val strokeWidth = 3.5f.dp.toPx()

        // ── Clock face ────────────────────────────────────────────────────────
        drawCircle(color = container, radius = bodyRadius, center = Offset(cx, cy))
        drawCircle(
            color  = primary,
            radius = bodyRadius,
            center = Offset(cx, cy),
            style  = Stroke(width = strokeWidth),
        )

        // ── Bells (two small filled circles above the body) ───────────────────
        val bellRadius = bodyRadius * 0.21f
        val bellY      = cy - bodyRadius * 0.86f
        drawCircle(color = primary, radius = bellRadius, center = Offset(cx - bodyRadius * 0.52f, bellY))
        drawCircle(color = primary, radius = bellRadius, center = Offset(cx + bodyRadius * 0.52f, bellY))

        // ── Hour hand pointing to 7 o'clock ───────────────────────────────────
        // 7 o'clock = 210° clockwise from 12 → screen angle = (210 − 90)° = 120°
        val hourRad = Math.toRadians(120.0).toFloat()
        drawLine(
            color       = primary,
            start       = Offset(cx, cy),
            end         = Offset(cx + cos(hourRad) * bodyRadius * 0.44f,
                                 cy + sin(hourRad) * bodyRadius * 0.44f),
            strokeWidth = 4.5f.dp.toPx(),
            cap         = StrokeCap.Round,
        )

        // ── Minute hand pointing to 12 o'clock (straight up) ─────────────────
        drawLine(
            color       = primary,
            start       = Offset(cx, cy),
            end         = Offset(cx, cy - bodyRadius * 0.62f),
            strokeWidth = 3.dp.toPx(),
            cap         = StrokeCap.Round,
        )

        // ── Centre cap ────────────────────────────────────────────────────────
        drawCircle(color = primary, radius = 4.dp.toPx(), center = Offset(cx, cy))

        // ── Feet ──────────────────────────────────────────────────────────────
        val footRadius = bodyRadius * 0.13f
        val footY      = cy + bodyRadius + footRadius * 0.6f
        drawCircle(color = primary, radius = footRadius, center = Offset(cx - bodyRadius * 0.4f, footY))
        drawCircle(color = primary, radius = footRadius, center = Offset(cx + bodyRadius * 0.4f, footY))
    }
}
