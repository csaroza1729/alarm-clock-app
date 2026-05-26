package com.cdsar.alarmclock.ui.creategroup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cdsar.alarmclock.ui.asAmPm
import com.cdsar.alarmclock.ui.component.DayPatternPicker
import com.cdsar.alarmclock.ui.component.RingtoneRow
import com.cdsar.alarmclock.ui.component.TimePickerDialog
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateGroupScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateGroupViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedGroupId) {
        if (uiState.savedGroupId != null) onNavigateBack()
    }

    BackHandler(enabled = uiState.isPreviewMode) {
        viewModel.backToEdit()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(if (uiState.isPreviewMode) "Preview Alarms" else "New Alarm Group")
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.isPreviewMode) viewModel.backToEdit() else onNavigateBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor             = MaterialTheme.colorScheme.primary,
                    titleContentColor          = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
    ) { padding ->
        if (!uiState.isPreviewMode) {
            GroupFormContent(
                uiState   = uiState,
                viewModel = viewModel,
                modifier  = Modifier.padding(padding),
            )
        } else {
            AlarmPreviewContent(
                uiState   = uiState,
                viewModel = viewModel,
                modifier  = Modifier.padding(padding),
            )
        }
    }
}

// ── Phase 1: Group form ───────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupFormContent(
    uiState: CreateGroupUiState,
    viewModel: CreateGroupViewModel,
    modifier: Modifier = Modifier,
) {
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker   by remember { mutableStateOf(false) }
    var incrementText   by remember { mutableStateOf(uiState.incrementMinutes.toString()) }

    LaunchedEffect(uiState.incrementMinutes) {
        if (incrementText.toIntOrNull() != uiState.incrementMinutes) {
            incrementText = uiState.incrementMinutes.toString()
        }
    }

    if (showStartPicker) {
        TimePickerDialog(
            title       = "Start time",
            initialTime = uiState.startTime,
            onDismiss   = { showStartPicker = false },
            onConfirm   = { t -> viewModel.setStartTime(t); showStartPicker = false },
        )
    }
    if (showEndPicker) {
        TimePickerDialog(
            title       = "End time",
            initialTime = uiState.endTime,
            onDismiss   = { showEndPicker = false },
            onConfirm   = { t -> viewModel.setEndTime(t); showEndPicker = false },
        )
    }

    val inputColors = TextFieldDefaults.colors(
        focusedContainerColor   = MaterialTheme.colorScheme.primaryContainer,
        unfocusedContainerColor = MaterialTheme.colorScheme.primaryContainer,
        focusedLabelColor       = MaterialTheme.colorScheme.secondary,
        unfocusedLabelColor     = MaterialTheme.colorScheme.secondary,
        focusedTextColor        = MaterialTheme.colorScheme.primary,
        unfocusedTextColor      = MaterialTheme.colorScheme.primary,
    )

    Column(
        modifier            = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Spacer(Modifier.height(0.dp))

        OutlinedTextField(
            value         = uiState.label,
            onValueChange = viewModel::setLabel,
            label         = { Text("Label") },
            singleLine    = true,
            isError       = uiState.validationError != null && uiState.label.isBlank(),
            modifier      = Modifier.fillMaxWidth(),
            colors        = inputColors,
        )

        TimeRow(
            label   = "Start time",
            time    = uiState.startTime,
            onClick = { showStartPicker = true },
        )
        TimeRow(
            label   = "End time",
            time    = uiState.endTime,
            onClick = { showEndPicker = true },
        )

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Text("Interval (min)", style = MaterialTheme.typography.bodyLarge)
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilledTonalIconButton(
                    onClick = { viewModel.setIncrement(uiState.incrementMinutes - 1) },
                    enabled = uiState.incrementMinutes > 1,
                ) { Text("−") }
                OutlinedTextField(
                    value           = incrementText,
                    onValueChange   = { v ->
                        incrementText = v
                        v.toIntOrNull()?.let { viewModel.setIncrement(it) }
                    },
                    singleLine      = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier        = Modifier.width(72.dp),
                    colors          = inputColors,
                )
                FilledTonalIconButton(
                    onClick = { viewModel.setIncrement(uiState.incrementMinutes + 1) },
                    enabled = uiState.incrementMinutes < 60,
                ) { Text("+") }
            }
        }

        Text("Ringtone", style = MaterialTheme.typography.bodyLarge)
        RingtoneRow(
            ringtoneUri       = uiState.ringtoneUri,
            onRingtoneChanged = viewModel::setRingtoneUri,
        )

        Text("Days", style = MaterialTheme.typography.bodyLarge)
        DayPatternPicker(
            pattern  = uiState.dayPattern,
            onToggle = viewModel::toggleDay,
        )

        uiState.validationError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(onClick = viewModel::generatePreview, modifier = Modifier.fillMaxWidth()) {
            Text("Preview Alarms")
        }

        Spacer(Modifier.height(16.dp))
    }
}

// ── Phase 2: Alarm preview list ───────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AlarmPreviewContent(
    uiState: CreateGroupUiState,
    viewModel: CreateGroupViewModel,
    modifier: Modifier = Modifier,
) {
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    editingIndex?.let { idx ->
        val alarm = uiState.alarmPreviews.getOrNull(idx)
        if (alarm != null) {
            TimePickerDialog(
                title       = "Edit alarm time",
                initialTime = LocalTime.of(alarm.timeMinutes / 60, alarm.timeMinutes % 60),
                onDismiss   = { editingIndex = null },
                onConfirm   = { t ->
                    viewModel.setPreviewAlarmTime(idx, t.hour * 60 + t.minute)
                    editingIndex = null
                },
            )
        }
    }

    Column(
        modifier            = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Spacer(Modifier.height(4.dp))

        Text(
            "Tap a time to adjust it. Toggle switches to enable or disable individual alarms.",
            style    = MaterialTheme.typography.bodySmall,
            color    = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 4.dp),
        )

        HorizontalDivider()

        uiState.alarmPreviews.forEachIndexed { index, alarm ->
            PreviewAlarmRow(
                alarm      = alarm,
                onEditTime = { editingIndex = index },
                onToggle   = { viewModel.togglePreviewAlarm(index) },
            )
            if (index < uiState.alarmPreviews.lastIndex) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = 4.dp))
            }
        }

        HorizontalDivider()

        Spacer(Modifier.height(8.dp))

        uiState.validationError?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick  = viewModel::confirm,
            enabled  = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color       = MaterialTheme.colorScheme.onPrimary,
                )
            } else {
                Text("Confirm & Save")
            }
        }

        OutlinedButton(onClick = viewModel::backToEdit, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Edit")
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun PreviewAlarmRow(
    alarm: EditableAlarm,
    onEditTime: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val time = LocalTime.of(alarm.timeMinutes / 60, alarm.timeMinutes % 60)
    Row(
        modifier              = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onEditTime) {
            Text(
                time.asAmPm(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary.copy(alpha = if (alarm.isEnabled) 1f else 0.5f),
            )
        }
        Switch(
            checked         = alarm.isEnabled,
            onCheckedChange = { onToggle() },
            colors          = SwitchDefaults.colors(
                checkedThumbColor   = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor   = MaterialTheme.colorScheme.primary,
                uncheckedTrackColor = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}

@Composable
private fun TimeRow(
    label: String,
    time: LocalTime,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                time.asAmPm(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
