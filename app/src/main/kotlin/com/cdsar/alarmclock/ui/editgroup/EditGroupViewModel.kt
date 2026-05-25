package com.cdsar.alarmclock.ui.editgroup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import com.cdsar.alarmclock.domain.usecase.UpdateAlarmGroupUseCase
import com.cdsar.alarmclock.scheduler.AlarmScheduler
import com.cdsar.alarmclock.ui.ARG_GROUP_ID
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

data class EditGroupUiState(
    val isLoading: Boolean = true,
    val label: String = "",
    val startTime: LocalTime = LocalTime.of(7, 0),
    val endTime: LocalTime = LocalTime.of(8, 0),
    val incrementMinutes: Int = 15,
    val dayPattern: DayPattern = DayPattern.WEEKDAYS,
    val ringtoneUri: String = "",
    val validationError: String? = null,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val loadError: String? = null,
)

@HiltViewModel
class EditGroupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AlarmGroupRepository,
    private val updateAlarmGroup: UpdateAlarmGroupUseCase,
    private val scheduler: AlarmScheduler,
) : ViewModel() {

    private val groupId: Long = checkNotNull(savedStateHandle[ARG_GROUP_ID])

    private val _uiState = MutableStateFlow(EditGroupUiState())
    val uiState: StateFlow<EditGroupUiState> = _uiState.asStateFlow()

    private var originalGroup: AlarmGroup? = null

    init {
        viewModelScope.launch {
            val group = repository.getById(groupId)
            if (group == null) {
                _uiState.update { it.copy(isLoading = false, loadError = "Group not found") }
            } else {
                originalGroup = group
                _uiState.update {
                    it.copy(
                        isLoading        = false,
                        label            = group.label,
                        startTime        = group.startTime,
                        endTime          = group.endTime,
                        incrementMinutes = group.incrementMinutes,
                        dayPattern       = group.dayPattern,
                        ringtoneUri      = group.ringtoneUri,
                    )
                }
            }
        }
    }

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

    fun save() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, validationError = null) }
            updateAlarmGroup(
                id               = groupId,
                label            = state.label,
                startTime        = state.startTime,
                endTime          = state.endTime,
                incrementMinutes = state.incrementMinutes,
                dayPattern       = state.dayPattern,
                ringtoneUri      = state.ringtoneUri,
            ).onSuccess {
                val staleGroup = originalGroup
                val updated = repository.getById(groupId)
                // Cancel using the original group (to compute old request codes), then reschedule.
                if (staleGroup != null) scheduler.cancel(staleGroup)
                if (updated != null && updated.isEnabled) scheduler.schedule(updated)
                originalGroup = updated
                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, validationError = e.message) }
            }
        }
    }
}
