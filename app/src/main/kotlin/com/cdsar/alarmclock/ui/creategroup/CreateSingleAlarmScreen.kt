package com.cdsar.alarmclock.ui.creategroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cdsar.alarmclock.ui.asAmPm
import com.cdsar.alarmclock.ui.component.DayPatternPicker
import com.cdsar.alarmclock.ui.component.RingtoneRow
import com.cdsar.alarmclock.ui.component.TimePickerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSingleAlarmScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateSingleAlarmViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedId) {
        if (uiState.savedId != null) onNavigateBack()
    }

    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        TimePickerDialog(
            title       = "Alarm time",
            initialTime = uiState.time,
            onDismiss   = { showTimePicker = false },
            onConfirm   = { t -> viewModel.setTime(t); showTimePicker = false },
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("New Alarm") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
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
        Column(
            modifier            = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(0.dp))

            OutlinedCard(
                onClick  = { showTimePicker = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier         = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text  = uiState.time.asAmPm(),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            OutlinedTextField(
                value         = uiState.label,
                onValueChange = viewModel::setLabel,
                label         = { Text("Label (optional)") },
                singleLine    = true,
                modifier      = Modifier.fillMaxWidth(),
                colors        = inputColors,
            )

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

            Button(
                onClick  = viewModel::save,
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
                    Text("Save")
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
