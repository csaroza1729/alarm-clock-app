package com.cdsar.alarmclock.ui.grouplist

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.model.DayPattern.Companion.EVERY_DAY
import com.cdsar.alarmclock.ui.asAmPm
import com.cdsar.alarmclock.ui.component.DayPatternPicker
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.cos
import kotlin.math.sin

private val DAY_ORDER = listOf(
    DayOfWeek.SUNDAY    to "Su",
    DayOfWeek.MONDAY    to "Mo",
    DayOfWeek.TUESDAY   to "Tu",
    DayOfWeek.WEDNESDAY to "We",
    DayOfWeek.THURSDAY  to "Th",
    DayOfWeek.FRIDAY    to "Fr",
    DayOfWeek.SATURDAY  to "Sa",
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GroupListScreen(
    onCreateGroup: () -> Unit,
    onCreateSingleAlarm: () -> Unit,
    onGroupClick: (Long) -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: GroupListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ms = uiState.multiSelectState

    var pendingDeleteGroup    by remember { mutableStateOf<AlarmGroup?>(null) }
    var pendingTodaySnooze   by remember { mutableStateOf<AlarmGroup?>(null) }
    var showAddDialog        by remember { mutableStateOf(false) }

    var showMultiDeleteConfirm by remember { mutableStateOf(false) }
    var showCreateGroupDialog  by remember { mutableStateOf(false) }
    var showMoveToGroupSheet   by remember { mutableStateOf(false) }

    BackHandler(enabled = ms.isActive) { viewModel.exitMultiSelect() }

    uiState.errorMessage?.let { msg ->
        LaunchedEffect(msg) { viewModel.clearError() }
    }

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

    if (showMultiDeleteConfirm) {
        MultiSelectDeleteConfirmDialog(
            selectionCount = ms.selectionCount,
            onConfirm = { showMultiDeleteConfirm = false; viewModel.deleteSelected() },
            onDismiss = { showMultiDeleteConfirm = false },
        )
    }

    if (showCreateGroupDialog) {
        CreateGroupFromSelectionDialog(
            onConfirm = { label, dayPattern ->
                showCreateGroupDialog = false
                viewModel.createGroupFromSelected(label, dayPattern)
            },
            onDismiss = { showCreateGroupDialog = false },
        )
    }

    if (showMoveToGroupSheet) {
        MoveToGroupBottomSheet(
            items           = uiState.items,
            onGroupSelected = { targetId ->
                showMoveToGroupSheet = false
                viewModel.moveSelectedToGroup(targetId)
            },
            onDismiss = { showMoveToGroupSheet = false },
        )
    }

    pendingTodaySnooze?.let { group ->
        TodaySnoozeBottomSheet(
            onTurnOffForToday = {
                viewModel.turnOffForToday(group.id)
                pendingTodaySnooze = null
            },
            onDisableEntirely = {
                viewModel.toggleGroup(group.id)
                pendingTodaySnooze = null
            },
            onKeepOn = { pendingTodaySnooze = null },
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            AnimatedContent(
                targetState = ms.isActive,
                transitionSpec = {
                    (fadeIn() + slideInVertically { -it }) togetherWith
                        (fadeOut() + slideOutVertically { -it })
                },
                label = "topBarSwitch",
            ) { isMultiSelect ->
                if (isMultiSelect) {
                    ContextualActionBar(
                        selectionCount = ms.selectionCount,
                        onClose        = { viewModel.exitMultiSelect() },
                        onCreateGroup  = { showCreateGroupDialog = true },
                        onMoveToGroup  = { showMoveToGroupSheet = true },
                        onDelete       = { showMultiDeleteConfirm = true },
                    )
                } else {
                    TopAppBar(
                        title   = { Text("Alarms") },
                        actions = {
                            IconButton(onClick = onNavigateToSettings) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor         = MaterialTheme.colorScheme.primary,
                            titleContentColor      = MaterialTheme.colorScheme.onPrimary,
                            actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(visible = !ms.isActive, enter = fadeIn(), exit = fadeOut()) {
                FloatingActionButton(
                    onClick        = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor   = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add alarm")
                }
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
                    modifier   = Modifier.fillMaxSize().padding(padding),
                )
            }
            else -> {
                LazyColumn(
                    contentPadding      = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier            = Modifier.padding(padding),
                ) {
                    uiState.nextAlarm?.let { next ->
                        item(key = "next_alarm") { NextAlarmCard(next = next) }
                    }
                    items(uiState.items, key = { it.group.id }) { item ->
                        if (item.isSingleAlarm) {
                            SingleAlarmCard(
                                item               = item,
                                onToggleGroup      = {
                                    if (item.group.isEnabled && !item.group.isSnoozedForToday && item.group.dayPattern.bits != 0)
                                        pendingTodaySnooze = item.group
                                    else
                                        viewModel.toggleGroup(item.group.id)
                                },
                                onDelete           = { pendingDeleteGroup = item.group },
                                onTap              = { onGroupClick(item.group.id) },
                                onCancelSnooze     = { viewModel.cancelSnooze(item.group.id) },
                                onReEnableForToday = { viewModel.reEnableForToday(item.group.id) },
                                multiSelectActive  = ms.isActive,
                                isSelected         = ms.isGroupSelected(item.group.id),
                                onToggleSelection  = { viewModel.toggleGroupInMultiSelect(item.group.id) },
                                onEnterMultiSelect = { viewModel.enterMultiSelectViaGroup(item.group.id) },
                            )
                        } else {
                            GroupCard(
                                item                       = item,
                                onToggleGroup              = {
                                    if (item.group.isEnabled && !item.group.isSnoozedForToday && item.group.dayPattern.bits != 0)
                                        pendingTodaySnooze = item.group
                                    else
                                        viewModel.toggleGroup(item.group.id)
                                },
                                onToggleAlarm              = { idx -> viewModel.toggleSingleAlarmSlot(item.group.id, idx) },
                                onDelete                   = { pendingDeleteGroup = item.group },
                                onTap                      = { onGroupClick(item.group.id) },
                                onCancelSnooze             = { viewModel.cancelSnooze(item.group.id) },
                                onReEnableForToday         = { viewModel.reEnableForToday(item.group.id) },
                                multiSelectActive          = ms.isActive,
                                isSelected                 = ms.isGroupSelected(item.group.id),
                                isPartial                  = ms.isGroupPartial(item.group.id),
                                onToggleSelection          = { viewModel.toggleGroupInMultiSelect(item.group.id) },
                                onEnterMultiSelect         = { viewModel.enterMultiSelectViaGroup(item.group.id) },
                                isAlarmSelected            = { idx -> ms.isAlarmSelected(item.group.id, idx) },
                                onToggleAlarmSelect        = { idx -> viewModel.toggleAlarmInMultiSelect(item.group.id, idx) },
                                onEnterMultiSelectViaAlarm = { idx -> viewModel.enterMultiSelectViaAlarm(item.group.id, idx) },
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Contextual action bar ─────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContextualActionBar(
    selectionCount: Int,
    onClose: () -> Unit,
    onCreateGroup: () -> Unit,
    onMoveToGroup: () -> Unit,
    onDelete: () -> Unit,
) {
    TopAppBar(
        title = { Text("$selectionCount selected") },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Exit selection")
            }
        },
        actions = {
            TextButton(onClick = onCreateGroup) { Text("New Group") }
            TextButton(onClick = onMoveToGroup) { Text("Move") }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector        = Icons.Default.Delete,
                    contentDescription = "Delete selected",
                    tint               = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor             = MaterialTheme.colorScheme.primary,
            titleContentColor          = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor     = MaterialTheme.colorScheme.onPrimary,
        ),
    )
}

// ── Selection indicator icon ──────────────────────────────────────────────────

@Composable
private fun SelectionIcon(
    isSelected: Boolean,
    isPartial: Boolean,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isSelected || isPartial -> MaterialTheme.colorScheme.primary
            else                    -> Color.Transparent
        },
        label = "selectionBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected || isPartial) MaterialTheme.colorScheme.primary
                      else MaterialTheme.colorScheme.outline,
        label = "selectionBorder",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected || isPartial) MaterialTheme.colorScheme.onPrimary
                      else Color.Transparent,
        label = "selectionIcon",
    )

    Box(
        modifier         = modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(2.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        when {
            isSelected -> Icon(
                imageVector        = Icons.Default.Check,
                contentDescription = "Selected",
                modifier           = Modifier.size(14.dp),
                tint               = iconTint,
            )
            isPartial  -> {
                val dashColor = iconTint
                Canvas(modifier = Modifier.size(14.dp)) {
                    drawLine(
                        color       = dashColor,
                        start       = Offset(0f, size.height / 2f),
                        end         = Offset(size.width, size.height / 2f),
                        strokeWidth = size.height * 0.22f,
                        cap         = StrokeCap.Round,
                    )
                }
            }
        }
    }
}

// ── Next alarm card ───────────────────────────────────────────────────────────

@Composable
private fun NextAlarmCard(next: NextAlarmUiState, modifier: Modifier = Modifier) {
    val time         = LocalTime.of(next.timeMinutes / 60, next.timeMinutes % 60)
    val relativeText = remember(next.triggerMillis) { formatRelativeTime(next.triggerMillis) }

    Card(
        colors   = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(MaterialTheme.colorScheme.primary),
            )
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                Text(
                    text  = "Next alarm",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    Text(
                        text  = time.asAmPm(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text  = relativeText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                if (next.label.isNotBlank()) {
                    Text(
                        text  = next.label,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }
    }
}

private fun formatRelativeTime(triggerMillis: Long): String {
    val now     = System.currentTimeMillis()
    val diff    = triggerMillis - now
    if (diff <= 0) return "Now"
    val minutes = (diff / 60_000).toInt()
    if (minutes < 60) return "in ${minutes}m"
    val hours = minutes / 60
    val mins  = minutes % 60
    if (hours < 24) return if (mins == 0) "in ${hours}h" else "in ${hours}h ${mins}m"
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
        shape        = RoundedCornerShape(50),
        color        = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text     = text,
            style    = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun DayBubble(label: String, active: Boolean) {
    Surface(
        shape        = CircleShape,
        color        = if (active) MaterialTheme.colorScheme.primaryContainer
                       else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                       else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        modifier     = Modifier.size(26.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp))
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
            modifier          = Modifier.padding(start = 8.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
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

// ── Resumes tomorrow badge ────────────────────────────────────────────────────

@Composable
private fun ResumesTomorrowBadge(onCancel: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        shape        = RoundedCornerShape(50),
        color        = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier     = modifier,
    ) {
        Row(
            modifier          = Modifier.padding(start = 8.dp, end = 4.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Resumes tomorrow", style = MaterialTheme.typography.labelSmall)
            Icon(
                imageVector        = Icons.Default.Close,
                contentDescription = "Re-enable today",
                modifier           = Modifier
                    .size(16.dp)
                    .padding(start = 2.dp)
                    .clickable { onCancel() },
            )
        }
    }
}

// ── Today-snooze bottom sheet ─────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodaySnoozeBottomSheet(
    onTurnOffForToday: () -> Unit,
    onDisableEntirely: () -> Unit,
    onKeepOn: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onKeepOn, sheetState = sheetState) {
        Column(
            modifier            = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text  = "Turn off alarm",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(vertical = 8.dp),
            )
            HorizontalDivider()
            Spacer(Modifier.height(4.dp))
            TodaySnoozeOption(
                title       = "Turn off for today only",
                description = "Alarm resumes on its next scheduled day.",
                onClick     = onTurnOffForToday,
            )
            TodaySnoozeOption(
                title       = "Disable entirely",
                description = "All future occurrences are cancelled.",
                onClick     = onDisableEntirely,
            )
            TodaySnoozeOption(
                title       = "Keep on",
                description = "Dismiss — alarm stays enabled.",
                onClick     = onKeepOn,
            )
        }
    }
}

@Composable
private fun TodaySnoozeOption(
    title: String,
    description: String,
    onClick: () -> Unit,
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ── Switch colors helper ──────────────────────────────────────────────────────

@Composable
private fun themedSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor   = MaterialTheme.colorScheme.onPrimary,
    checkedTrackColor   = MaterialTheme.colorScheme.primary,
    uncheckedTrackColor = MaterialTheme.colorScheme.outline,
)

// ── Single alarm card ─────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SingleAlarmCard(
    item: GroupListItemUiState,
    onToggleGroup: () -> Unit,
    onDelete: () -> Unit,
    onTap: () -> Unit,
    onCancelSnooze: () -> Unit,
    onReEnableForToday: () -> Unit,
    multiSelectActive: Boolean,
    isSelected: Boolean,
    onToggleSelection: () -> Unit,
    onEnterMultiSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val group = item.group

    val cardBorderWidth by animateDpAsState(
        targetValue = if (isSelected && multiSelectActive) 2.dp else 0.5.dp,
        label = "singleCardBorderWidth",
    )
    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isSelected        -> MaterialTheme.colorScheme.primary
            multiSelectActive -> MaterialTheme.colorScheme.outlineVariant
            else              -> MaterialTheme.colorScheme.outline
        },
        label = "singleCardBorder",
    )

    val effectivelyOff = !group.isEnabled || item.isSnoozedForToday
    ElevatedCard(
        colors   = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (effectivelyOff) 0.5f else 1f)
            .border(cardBorderWidth, cardBorderColor, CardDefaults.elevatedShape)
            .combinedClickable(
                onClick     = { if (multiSelectActive) onToggleSelection() else onTap() },
                onLongClick = { if (!multiSelectActive) onEnterMultiSelect() },
            ),
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 4.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (multiSelectActive) {
                SelectionIcon(isSelected = isSelected, isPartial = false)
                Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = group.startTime.asAmPm(), style = MaterialTheme.typography.headlineMedium)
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
                    if (item.hasSnoozedAlarm) SnoozeBadge(onCancel = onCancelSnooze)
                    if (item.isSnoozedForToday) ResumesTomorrowBadge(onCancel = onReEnableForToday)
                }
            }
            if (!multiSelectActive) {
                Switch(
                    checked         = group.isEnabled,
                    onCheckedChange = { onToggleGroup() },
                    colors          = themedSwitchColors(),
                )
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
}

// ── Group card with collapsible alarm list ────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroupCard(
    item: GroupListItemUiState,
    onToggleGroup: () -> Unit,
    onToggleAlarm: (Int) -> Unit,
    onDelete: () -> Unit,
    onTap: () -> Unit,
    onCancelSnooze: () -> Unit,
    onReEnableForToday: () -> Unit,
    multiSelectActive: Boolean,
    isSelected: Boolean,
    isPartial: Boolean,
    onToggleSelection: () -> Unit,
    onEnterMultiSelect: () -> Unit,
    isAlarmSelected: (Int) -> Boolean,
    onToggleAlarmSelect: (Int) -> Unit,
    onEnterMultiSelectViaAlarm: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val group = item.group
    var expanded by remember { mutableStateOf(true) }
    val chevronAngle by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "chevron")

    val cardBorderWidth by animateDpAsState(
        targetValue = when {
            (isSelected || isPartial) && multiSelectActive -> 2.dp
            else                                           -> 0.5.dp
        },
        label = "groupCardBorderWidth",
    )
    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isSelected        -> MaterialTheme.colorScheme.primary
            isPartial         -> MaterialTheme.colorScheme.secondary
            multiSelectActive -> MaterialTheme.colorScheme.outlineVariant
            else              -> MaterialTheme.colorScheme.outline
        },
        label = "groupCardBorder",
    )

    val effectivelyOff = !group.isEnabled || item.isSnoozedForToday
    ElevatedCard(
        colors   = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (effectivelyOff) 0.5f else 1f)
            .border(cardBorderWidth, cardBorderColor, CardDefaults.elevatedShape)
            .combinedClickable(
                onClick     = { if (multiSelectActive) onToggleSelection() else onTap() },
                onLongClick = { if (!multiSelectActive) onEnterMultiSelect() },
            ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // ── Header row ────────────────────────────────────────────────────
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (multiSelectActive) {
                    SelectionIcon(isSelected = isSelected, isPartial = isPartial)
                    Spacer(Modifier.width(12.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text  = group.label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        DayChipRow(pattern = group.dayPattern)
                        if (item.hasSnoozedAlarm) SnoozeBadge(onCancel = onCancelSnooze)
                        if (item.isSnoozedForToday) ResumesTomorrowBadge(onCancel = onReEnableForToday)
                    }
                }
                if (!multiSelectActive) {
                    Switch(
                        checked         = group.isEnabled,
                        onCheckedChange = { onToggleGroup() },
                        colors          = themedSwitchColors(),
                    )
                }
                if (item.alarms.isNotEmpty() && !multiSelectActive) {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector        = Icons.Default.KeyboardArrowDown,
                            contentDescription = if (expanded) "Collapse alarms" else "Expand alarms",
                            modifier           = Modifier.rotate(chevronAngle),
                        )
                    }
                }
                if (!multiSelectActive) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector        = Icons.Default.Delete,
                            contentDescription = "Delete ${group.label}",
                            tint               = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }

            // ── Collapsible alarm list ────────────────────────────────────────
            val showAlarms = if (multiSelectActive) item.alarms.isNotEmpty()
                             else expanded && item.alarms.isNotEmpty()
            AnimatedVisibility(visible = showAlarms) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    item.alarms.forEachIndexed { listIndex, alarm ->
                        AlarmTimeRow(
                            alarm             = alarm,
                            groupEnabled      = group.isEnabled,
                            onToggle          = { onToggleAlarm(alarm.index) },
                            multiSelectActive = multiSelectActive,
                            isSelected        = isAlarmSelected(alarm.index),
                            onToggleSelection = { onToggleAlarmSelect(alarm.index) },
                            onEnterMultiSelect = { onEnterMultiSelectViaAlarm(alarm.index) },
                        )
                        if (listIndex < item.alarms.lastIndex) {
                            HorizontalDivider(
                                modifier  = Modifier.padding(horizontal = 16.dp),
                                thickness = 0.5.dp,
                                color     = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Individual alarm time row ─────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlarmTimeRow(
    alarm: AlarmRowUiState,
    groupEnabled: Boolean,
    onToggle: () -> Unit,
    multiSelectActive: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelection: () -> Unit = {},
    onEnterMultiSelect: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val time    = LocalTime.of(alarm.timeMinutes / 60, alarm.timeMinutes % 60)
    val enabled = groupEnabled && alarm.isEnabled

    val rowBgColor by animateColorAsState(
        targetValue = if (multiSelectActive && isSelected)
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        else
            Color.Transparent,
        label = "alarmRowBg",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(rowBgColor)
            .combinedClickable(
                onClick     = { if (multiSelectActive) onToggleSelection() },
                onLongClick = { if (!multiSelectActive) onEnterMultiSelect() },
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        if (multiSelectActive) {
            SelectionIcon(isSelected = isSelected, isPartial = false)
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text     = time.asAmPm(),
            style    = MaterialTheme.typography.bodyLarge,
            color    = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.5f),
            modifier = Modifier.weight(1f),
        )
        if (!multiSelectActive) {
            Switch(
                checked         = alarm.isEnabled,
                onCheckedChange = { onToggle() },
                enabled         = groupEnabled,
                colors          = themedSwitchColors(),
            )
        }
    }
}

// ── Multi-select dialogs ──────────────────────────────────────────────────────

@Composable
private fun MultiSelectDeleteConfirmDialog(
    selectionCount: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val noun = if (selectionCount == 1) "item" else "items"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete $selectionCount $noun?") },
        text  = { Text("All selected alarms will be cancelled and removed.") },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Delete") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun CreateGroupFromSelectionDialog(
    onConfirm: (label: String, dayPattern: DayPattern) -> Unit,
    onDismiss: () -> Unit,
) {
    var label      by remember { mutableStateOf("") }
    var dayPattern by remember { mutableStateOf(EVERY_DAY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Group") },
        text  = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value         = label,
                    onValueChange = { label = it },
                    label         = { Text("Group Name") },
                    modifier      = Modifier.fillMaxWidth(),
                    singleLine    = true,
                )
                Text("Active Days", style = MaterialTheme.typography.labelMedium)
                DayPatternPicker(
                    pattern  = dayPattern,
                    onToggle = { day ->
                        dayPattern = DayPattern(
                            if (dayPattern.contains(day)) dayPattern.bits and (1 shl (day.value - 1)).inv()
                            else dayPattern.bits or (1 shl (day.value - 1))
                        )
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(label, dayPattern) },
                enabled = label.isNotBlank() && !dayPattern.isEmpty(),
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoveToGroupBottomSheet(
    items: List<GroupListItemUiState>,
    onGroupSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.padding(bottom = 32.dp)) {
            Text(
                text     = "Move to Group",
                style    = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            HorizontalDivider()
            items.forEach { item ->
                val group = item.group
                val label = group.label.ifBlank { group.startTime.asAmPm() }
                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .clickable { onGroupSelected(group.id) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = label, style = MaterialTheme.typography.bodyLarge)
                        val sub = if (item.isSingleAlarm) group.startTime.asAmPm()
                                  else "${item.alarms.size} alarm${if (item.alarms.size == 1) "" else "s"}"
                        Text(
                            text  = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                HorizontalDivider(
                    modifier  = Modifier.padding(horizontal = 16.dp),
                    thickness = 0.5.dp,
                    color     = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                )
            }
        }
    }
}

// ── Empty state ───────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(onAddAlarm: () -> Unit, modifier: Modifier = Modifier) {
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
        Button(onClick = onAddAlarm, modifier = Modifier.fillMaxWidth()) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Add your first alarm")
        }
    }
}

// ── Alarm clock illustration (Canvas) ────────────────────────────────────────

@Composable
private fun AlarmClockIllustration(modifier: Modifier = Modifier) {
    val primary   = MaterialTheme.colorScheme.primary
    val container = MaterialTheme.colorScheme.primaryContainer

    Canvas(modifier = modifier.size(148.dp)) {
        val cx          = size.width / 2f
        val cy          = size.height * 0.56f
        val bodyRadius  = size.width * 0.32f
        val strokeWidth = 3.5f.dp.toPx()

        drawCircle(color = container, radius = bodyRadius, center = Offset(cx, cy))
        drawCircle(color = primary, radius = bodyRadius, center = Offset(cx, cy), style = Stroke(width = strokeWidth))

        val bellRadius = bodyRadius * 0.21f
        val bellY      = cy - bodyRadius * 0.86f
        drawCircle(color = primary, radius = bellRadius, center = Offset(cx - bodyRadius * 0.52f, bellY))
        drawCircle(color = primary, radius = bellRadius, center = Offset(cx + bodyRadius * 0.52f, bellY))

        val hourRad = Math.toRadians(120.0).toFloat()
        drawLine(
            color       = primary,
            start       = Offset(cx, cy),
            end         = Offset(cx + cos(hourRad) * bodyRadius * 0.44f, cy + sin(hourRad) * bodyRadius * 0.44f),
            strokeWidth = 4.5f.dp.toPx(),
            cap         = StrokeCap.Round,
        )
        drawLine(
            color       = primary,
            start       = Offset(cx, cy),
            end         = Offset(cx, cy - bodyRadius * 0.62f),
            strokeWidth = 3.dp.toPx(),
            cap         = StrokeCap.Round,
        )
        drawCircle(color = primary, radius = 4.dp.toPx(), center = Offset(cx, cy))

        val footRadius = bodyRadius * 0.13f
        val footY      = cy + bodyRadius + footRadius * 0.6f
        drawCircle(color = primary, radius = footRadius, center = Offset(cx - bodyRadius * 0.4f, footY))
        drawCircle(color = primary, radius = footRadius, center = Offset(cx + bodyRadius * 0.4f, footY))
    }
}
