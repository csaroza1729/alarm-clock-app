package com.cdsar.alarmclock.ui.creategroup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import com.cdsar.alarmclock.domain.usecase.CreateSingleAlarmUseCase
import com.cdsar.alarmclock.scheduler.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

data class CreateSingleAlarmUiState(
    val label: String = "",
    val time: LocalTime = LocalTime.of(7, 0),
    val dayPattern: DayPattern = DayPattern.EVERY_DAY,
    val ringtoneUri: String = "",
    val validationError: String? = null,
    val isSaving: Boolean = false,
    val savedId: Long? = null,
)

@HiltViewModel
class CreateSingleAlarmViewModel @Inject constructor(
    private val createSingleAlarm: CreateSingleAlarmUseCase,
    private val repository: AlarmGroupRepository,
    private val scheduler: AlarmScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateSingleAlarmUiState())
    val uiState: StateFlow<CreateSingleAlarmUiState> = _uiState.asStateFlow()

    fun setLabel(label: String) = _uiState.update { it.copy(label = label) }

    fun setTime(time: LocalTime) = _uiState.update { it.copy(time = time) }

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
            createSingleAlarm(
                label       = state.label,
                time        = state.time,
                dayPattern  = state.dayPattern,
                ringtoneUri = state.ringtoneUri,
            ).onSuccess { id ->
                val group = repository.getById(id) ?: return@onSuccess
                scheduler.schedule(group)
                _uiState.update { it.copy(isSaving = false, savedId = id) }
            }.onFailure { e ->
                _uiState.update { it.copy(isSaving = false, validationError = e.message) }
            }
        }
    }
}
