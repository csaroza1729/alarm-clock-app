package com.cdsar.alarmclock.ui.groupdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import com.cdsar.alarmclock.domain.usecase.DeleteAlarmGroupUseCase
import com.cdsar.alarmclock.domain.usecase.ToggleAlarmGroupUseCase
import com.cdsar.alarmclock.scheduler.AlarmScheduler
import com.cdsar.alarmclock.ui.ARG_GROUP_ID
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GroupDetailUiState(
    val isLoading: Boolean = true,
    val group: AlarmGroup? = null,
    val isDeleted: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class GroupDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: AlarmGroupRepository,
    private val toggleAlarmGroup: ToggleAlarmGroupUseCase,
    private val deleteAlarmGroup: DeleteAlarmGroupUseCase,
    private val scheduler: AlarmScheduler,
) : ViewModel() {

    private val groupId: Long = checkNotNull(savedStateHandle[ARG_GROUP_ID])

    private val _uiState = MutableStateFlow(GroupDetailUiState())
    val uiState: StateFlow<GroupDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAll()
                .map { groups -> groups.find { it.id == groupId } }
                .catch { e -> _uiState.update { it.copy(isLoading = false, errorMessage = e.message) } }
                .collect { group ->
                    _uiState.update { current ->
                        when {
                            group != null    -> current.copy(isLoading = false, group = group)
                            current.isLoading -> current.copy(isLoading = false)  // not found on first load
                            else             -> current.copy(isDeleted = true)    // removed while screen open
                        }
                    }
                }
        }
    }

    fun toggleGroup() {
        viewModelScope.launch {
            toggleAlarmGroup(groupId)
                .onSuccess {
                    val updated = repository.getById(groupId) ?: return@onSuccess
                    if (updated.isEnabled) scheduler.schedule(updated) else scheduler.cancel(updated)
                }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
        }
    }

    fun deleteGroup() {
        viewModelScope.launch {
            _uiState.value.group?.let { scheduler.cancel(it) }
            deleteAlarmGroup(groupId)
                .onSuccess { _uiState.update { it.copy(isDeleted = true) } }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}
