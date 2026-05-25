package com.cdsar.alarmclock.ui.creategroup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import com.cdsar.alarmclock.domain.usecase.CreateAlarmGroupUseCase
import com.cdsar.alarmclock.scheduler.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject

data class EditableAlarm(
    val index: Int,
    val timeMinutes: Int,
    val isEnabled: Boolean = true,
)

data class CreateGroupUiState(
    val label: String = "",
    val startTime: LocalTime = LocalTime.of(7, 0),
    val endTime: LocalTime = LocalTime.of(8, 0),
    val incrementMinutes: Int = 15,
    val dayPattern: DayPattern = DayPattern.WEEKDAYS,
    val ringtoneUri: String = "",
    val validationError: String? = null,
    val isSaving: Boolean = false,
    val savedGroupId: Long? = null,
    /** True once the user has tapped "Preview Alarms" and passed validation. */
    val isPreviewMode: Boolean = false,
    /** Derived alarm list shown in the preview phase; may have per-item edits. */
    val alarmPreviews: List<EditableAlarm> = emptyList(),
)

@HiltViewModel
class CreateGroupViewModel @Inject constructor(
    private val createAlarmGroup: CreateAlarmGroupUseCase,
    private val repository: AlarmGroupRepository,
    private val scheduler: AlarmScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateGroupUiState())
    val uiState: StateFlow<CreateGroupUiState> = _uiState.asStateFlow()

    // ── Phase-1 field setters ─────────────────────────────────────────────────

    fun setLabel(label: String) =
        _uiState.update { it.copy(label = label, validationError = null) }

    fun setStartTime(time: LocalTime) = _uiState.update { state ->
        val gap = ChronoUnit.MINUTES.between(state.startTime, state.endTime).coerceAtLeast(0)
        state.copy(startTime = time, endTime = time.plusMinutes(gap))
    }
    fun setEndTime(time: LocalTime) = _uiState.update { it.copy(endTime = time) }

    fun setIncrement(minutes: Int) =
        _uiState.update { it.copy(incrementMinutes = minutes.coerceIn(1, 60)) }

    fun setRingtoneUri(uri: String) = _uiState.update { it.copy(ringtoneUri = uri) }

    fun toggleDay(day: DayOfWeek) = _uiState.update { state ->
        val updated = if (state.dayPattern.contains(day)) {
            state.dayPattern - DayPattern.of(day)
        } else {
            state.dayPattern + DayPattern.of(day)
        }
        state.copy(dayPattern = updated)
    }

    // ── Phase transition ──────────────────────────────────────────────────────

    /** Validates the current form state and, if valid, switches to preview mode. */
    fun generatePreview() {
        val state = _uiState.value
        if (state.label.isBlank()) {
            _uiState.update { it.copy(validationError = "Label must not be blank") }
            return
        }
        if (state.startTime >= state.endTime) {
            _uiState.update { it.copy(validationError = "Start time must be before end time") }
            return
        }
        if (state.dayPattern.isEmpty()) {
            _uiState.update { it.copy(validationError = "At least one day must be selected") }
            return
        }
        val start = state.startTime.hour * 60 + state.startTime.minute
        val end   = state.endTime.hour * 60   + state.endTime.minute
        val previews = (start..end step state.incrementMinutes).mapIndexed { idx, mins ->
            EditableAlarm(index = idx, timeMinutes = mins)
        }
        _uiState.update { it.copy(
            isPreviewMode   = true,
            alarmPreviews   = previews,
            validationError = null,
        ) }
    }

    /** Returns the user to the form without losing their inputs. */
    fun backToEdit() = _uiState.update { it.copy(isPreviewMode = false) }

    // ── Phase-2 preview mutators ──────────────────────────────────────────────

    fun togglePreviewAlarm(index: Int) = _uiState.update { state ->
        state.copy(alarmPreviews = state.alarmPreviews.mapIndexed { i, alarm ->
            if (i == index) alarm.copy(isEnabled = !alarm.isEnabled) else alarm
        })
    }

    fun setPreviewAlarmTime(index: Int, timeMinutes: Int) = _uiState.update { state ->
        state.copy(alarmPreviews = state.alarmPreviews.mapIndexed { i, alarm ->
            if (i == index) alarm.copy(timeMinutes = timeMinutes) else alarm
        })
    }

    // ── Confirm (save) ────────────────────────────────────────────────────────

    fun confirm() {
        val state = _uiState.value
        val previews = state.alarmPreviews
        val overrideTimes = previews.map { it.timeMinutes }
        val mask = previews.foldIndexed(0L) { idx, acc, alarm ->
            if (alarm.isEnabled) acc or (1L shl idx) else acc
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, validationError = null) }
            createAlarmGroup(
                label              = state.label,
                startTime          = state.startTime,
                endTime            = state.endTime,
                incrementMinutes   = state.incrementMinutes,
                dayPattern         = state.dayPattern,
                alarmTimesOverride = overrideTimes,
                enabledAlarmsMask  = mask,
                ringtoneUri        = state.ringtoneUri,
            ).onSuccess { id ->
                val group = repository.getById(id) ?: return@onSuccess
                scheduler.schedule(group)
                _uiState.update { it.copy(isSaving = false, savedGroupId = id) }
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, validationError = e.message) }
            }
        }
    }
}
