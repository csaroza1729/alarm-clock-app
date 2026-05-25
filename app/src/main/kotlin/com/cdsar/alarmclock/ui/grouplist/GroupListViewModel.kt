package com.cdsar.alarmclock.ui.grouplist

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.SnoozedAlarm
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository
import com.cdsar.alarmclock.domain.usecase.DeleteAlarmGroupUseCase
import com.cdsar.alarmclock.domain.usecase.ToggleAlarmGroupUseCase
import com.cdsar.alarmclock.domain.usecase.ToggleSingleAlarmUseCase
import com.cdsar.alarmclock.scheduler.AlarmReceiver
import com.cdsar.alarmclock.scheduler.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

data class AlarmRowUiState(
    val index: Int,
    val timeMinutes: Int,
    val isEnabled: Boolean,
)

data class NextAlarmUiState(
    val label: String,
    val timeMinutes: Int,
    val triggerMillis: Long,
)

data class GroupListItemUiState(
    val group: AlarmGroup,
    val alarms: List<AlarmRowUiState>,
    val isSingleAlarm: Boolean = false,
    val hasSnoozedAlarm: Boolean = false,
)

data class GroupListUiState(
    val isLoading: Boolean = true,
    val items: List<GroupListItemUiState> = emptyList(),
    val nextAlarm: NextAlarmUiState? = null,
    val errorMessage: String? = null,
)

@HiltViewModel
class GroupListViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: AlarmGroupRepository,
    private val snoozedAlarmRepository: SnoozedAlarmRepository,
    private val toggleAlarmGroup: ToggleAlarmGroupUseCase,
    private val toggleSingleAlarm: ToggleSingleAlarmUseCase,
    private val deleteAlarmGroup: DeleteAlarmGroupUseCase,
    private val scheduler: AlarmScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupListUiState())
    val uiState: StateFlow<GroupListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.observeAll(),
                snoozedAlarmRepository.observeAll(),
            ) { groups, snoozed ->
                val snoozedGroupIds = snoozedGroupIds(snoozed)
                val items = groups.toUiItems(snoozedGroupIds)
                val nextAlarm = computeNextAlarm(groups, snoozed)
                Triple(items, nextAlarm, null as String?)
            }
                .catch { e ->
                    emit(Triple(emptyList(), null, e.message))
                }
                .collect { (items, nextAlarm, error) ->
                    _uiState.update {
                        it.copy(
                            isLoading  = false,
                            items      = items,
                            nextAlarm  = nextAlarm,
                            errorMessage = error,
                        )
                    }
                }
        }
    }

    fun toggleGroup(id: Long) {
        viewModelScope.launch {
            toggleAlarmGroup(id)
                .onSuccess {
                    val updated = repository.getById(id) ?: return@onSuccess
                    if (updated.isEnabled) scheduler.schedule(updated) else scheduler.cancel(updated)
                }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
        }
    }

    fun toggleSingleAlarmSlot(groupId: Long, alarmIndex: Int) {
        viewModelScope.launch {
            toggleSingleAlarm(groupId, alarmIndex)
                .onSuccess { updated ->
                    scheduler.cancel(updated)
                    if (updated.isEnabled) scheduler.schedule(updated)
                }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
        }
    }

    fun deleteGroup(group: AlarmGroup) {
        viewModelScope.launch {
            scheduler.cancel(group)
            deleteAlarmGroup(group.id)
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.message) } }
        }
    }

    fun cancelSnooze(groupId: Long) {
        viewModelScope.launch {
            val snoozed = snoozedAlarmRepository.getByGroupId(groupId)
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            snoozed.forEach { snooze ->
                val pi = PendingIntent.getBroadcast(
                    context,
                    snooze.requestCode,
                    Intent(context, AlarmReceiver::class.java),
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
                )
                pi?.let { alarmManager.cancel(it) }
                snoozedAlarmRepository.deleteById(snooze.id)
            }
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}

// ── Next-alarm computation ────────────────────────────────────────────────────

private fun snoozedGroupIds(snoozed: List<SnoozedAlarm>): Set<Long> =
    snoozed.mapNotNull { it.groupId }.toSet()

private fun computeNextAlarm(
    groups: List<AlarmGroup>,
    snoozed: List<SnoozedAlarm>,
): NextAlarmUiState? {
    val now = ZonedDateTime.now()
    var best: Pair<Long, NextAlarmUiState>? = null

    // Snoozed alarms fire first if sooner than any regular alarm.
    snoozed.forEach { s ->
        if (s.snoozeUntilMillis > now.toInstant().toEpochMilli()) {
            val candidate = s.snoozeUntilMillis
            if (best == null || candidate < best!!.first) {
                best = candidate to NextAlarmUiState(
                    label        = s.label,
                    timeMinutes  = s.originalAlarmTimeMinutes,
                    triggerMillis = candidate,
                )
            }
        }
    }

    // Regular enabled alarms.
    groups.filter { it.isEnabled }.forEach { group ->
        group.dayPattern.toDaySet().forEach { day ->
            group.computeAlarmMinutes().forEachIndexed { index, timeMinutes ->
                if (!group.isAlarmEnabled(index)) return@forEachIndexed
                var trigger = now
                    .with(TemporalAdjusters.nextOrSame(day))
                    .withHour(timeMinutes / 60)
                    .withMinute(timeMinutes % 60)
                    .withSecond(0)
                    .withNano(0)
                if (!trigger.isAfter(now)) trigger = trigger.plusWeeks(1)
                val triggerMillis = trigger.toInstant().toEpochMilli()
                if (best == null || triggerMillis < best!!.first) {
                    best = triggerMillis to NextAlarmUiState(
                        label        = group.label.ifBlank { group.startTime.toString() },
                        timeMinutes  = timeMinutes,
                        triggerMillis = triggerMillis,
                    )
                }
            }
        }
    }

    return best?.second
}

// ── UI item mapping ───────────────────────────────────────────────────────────

private fun List<AlarmGroup>.toUiItems(snoozedGroupIds: Set<Long>): List<GroupListItemUiState> =
    map { group ->
        GroupListItemUiState(
            group = group,
            alarms = if (group.isSingleAlarm) emptyList()
                     else group.computeAlarmMinutes().mapIndexed { index, minutes ->
                         AlarmRowUiState(
                             index = index,
                             timeMinutes = minutes,
                             isEnabled = group.isAlarmEnabled(index),
                         )
                     },
            isSingleAlarm   = group.isSingleAlarm,
            hasSnoozedAlarm = group.id in snoozedGroupIds,
        )
    }
