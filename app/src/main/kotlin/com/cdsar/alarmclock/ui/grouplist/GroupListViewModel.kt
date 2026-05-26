package com.cdsar.alarmclock.ui.grouplist

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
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
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

// ── Multi-select state ────────────────────────────────────────────────────────

/** Uniquely identifies one alarm slot within a group. */
data class AlarmKey(val groupId: Long, val alarmIndex: Int)

data class MultiSelectState(
    val isActive: Boolean = false,
    /** Group headers that are fully selected (checkmark on header). */
    val selectedGroupIds: Set<Long> = emptySet(),
    /**
     * Individual alarm-row selections. When a group header is selected,
     * all of its alarm keys are also placed here. Single-alarm groups
     * never add keys here — their selection is tracked via [selectedGroupIds] only.
     */
    val selectedAlarmKeys: Set<AlarmKey> = emptySet(),
) {
    /**
     * Count of user-visible selected items:
     *  - Each fully-selected group (header) = 1
     *  - Each individual alarm not belonging to a fully-selected group = 1
     */
    val selectionCount: Int
        get() = selectedGroupIds.size +
            selectedAlarmKeys.count { it.groupId !in selectedGroupIds }

    fun isGroupSelected(groupId: Long): Boolean = groupId in selectedGroupIds

    fun isGroupPartial(groupId: Long): Boolean =
        groupId !in selectedGroupIds && selectedAlarmKeys.any { it.groupId == groupId }

    fun isAlarmSelected(groupId: Long, alarmIndex: Int): Boolean =
        groupId in selectedGroupIds || AlarmKey(groupId, alarmIndex) in selectedAlarmKeys
}

// ── UI state data classes ─────────────────────────────────────────────────────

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
    val isSnoozedForToday: Boolean = false,
)

data class GroupListUiState(
    val isLoading: Boolean = true,
    val items: List<GroupListItemUiState> = emptyList(),
    val nextAlarm: NextAlarmUiState? = null,
    val errorMessage: String? = null,
    val multiSelectState: MultiSelectState = MultiSelectState(),
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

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
                            isLoading    = false,
                            items        = items,
                            nextAlarm    = nextAlarm,
                            errorMessage = error,
                        )
                    }
                }
        }
    }

    // ── Normal (non-multi-select) operations ──────────────────────────────────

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

    fun turnOffForToday(groupId: Long) {
        viewModelScope.launch {
            val group = repository.getById(groupId) ?: return@launch
            val updated = group.copy(isSnoozedForToday = true, resumeAtMidnight = true)
            repository.save(updated)
            scheduler.cancelForToday(group)
            scheduler.scheduleMidnightReset(groupId)
        }
    }

    fun reEnableForToday(groupId: Long) {
        viewModelScope.launch {
            val group = repository.getById(groupId) ?: return@launch
            val updated = group.copy(isSnoozedForToday = false, resumeAtMidnight = false)
            repository.save(updated)
            scheduler.cancelMidnightReset(groupId)
            scheduler.cancel(group)
            if (updated.isEnabled) scheduler.schedule(updated)
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }

    // ── Multi-select: enter / exit ────────────────────────────────────────────

    /** Called from long-press on a group card header or single-alarm card. */
    fun enterMultiSelectViaGroup(groupId: Long) {
        val items = _uiState.value.items
        val item = items.find { it.group.id == groupId } ?: return
        val alarmKeys = item.alarms.map { AlarmKey(groupId, it.index) }.toSet()
        _uiState.update { state ->
            state.copy(
                multiSelectState = MultiSelectState(
                    isActive          = true,
                    selectedGroupIds  = setOf(groupId),
                    selectedAlarmKeys = alarmKeys,
                ),
            )
        }
    }

    /** Called from long-press on an individual alarm row. */
    fun enterMultiSelectViaAlarm(groupId: Long, alarmIndex: Int) {
        _uiState.update { state ->
            state.copy(
                multiSelectState = MultiSelectState(
                    isActive          = true,
                    selectedGroupIds  = emptySet(),
                    selectedAlarmKeys = setOf(AlarmKey(groupId, alarmIndex)),
                ),
            )
        }
    }

    fun exitMultiSelect() {
        _uiState.update { it.copy(multiSelectState = MultiSelectState()) }
    }

    // ── Multi-select: toggling ────────────────────────────────────────────────

    /** Toggles a group header: partial → fully selected; fully selected → deselected. */
    fun toggleGroupInMultiSelect(groupId: Long) {
        val items = _uiState.value.items
        val item  = items.find { it.group.id == groupId } ?: return
        val ms    = _uiState.value.multiSelectState

        val newMs = if (groupId in ms.selectedGroupIds) {
            // Deselect: remove group and all its alarm keys
            ms.copy(
                selectedGroupIds  = ms.selectedGroupIds - groupId,
                selectedAlarmKeys = ms.selectedAlarmKeys.filterNot { it.groupId == groupId }.toSet(),
            )
        } else {
            // Select all (covers both unselected and partial states)
            val alarmKeys = item.alarms.map { AlarmKey(groupId, it.index) }.toSet()
            ms.copy(
                selectedGroupIds  = ms.selectedGroupIds + groupId,
                selectedAlarmKeys = ms.selectedAlarmKeys + alarmKeys,
            )
        }
        _uiState.update { it.copy(multiSelectState = newMs) }
    }

    /** Toggles an individual alarm row; auto-promotes group when all alarms selected. */
    fun toggleAlarmInMultiSelect(groupId: Long, alarmIndex: Int) {
        val items = _uiState.value.items
        val item  = items.find { it.group.id == groupId } ?: return
        val ms    = _uiState.value.multiSelectState
        val key   = AlarmKey(groupId, alarmIndex)

        val newAlarmKeys = if (key in ms.selectedAlarmKeys) {
            ms.selectedAlarmKeys - key
        } else {
            ms.selectedAlarmKeys + key
        }

        // Auto-promote to full group selection when all alarm rows are now checked
        val groupAlarmIndices  = item.alarms.map { it.index }.toSet()
        val selectedForGroup   = newAlarmKeys.filter { it.groupId == groupId }.map { it.alarmIndex }.toSet()
        val isNowFullySelected = groupAlarmIndices.isNotEmpty() && selectedForGroup == groupAlarmIndices

        val newGroupIds = if (isNowFullySelected) {
            ms.selectedGroupIds + groupId
        } else {
            ms.selectedGroupIds - groupId
        }
        _uiState.update {
            it.copy(multiSelectState = ms.copy(
                selectedGroupIds  = newGroupIds,
                selectedAlarmKeys = newAlarmKeys,
            ))
        }
    }

    // ── Multi-select: bulk operations ─────────────────────────────────────────

    fun deleteSelected() {
        val state = _uiState.value
        val ms    = state.multiSelectState
        val items = state.items
        viewModelScope.launch {
            val effectiveKeys           = getEffectiveAlarmKeys(items, ms)
            val (toDelete, toUpdate)    = computeGroupChanges(items, effectiveKeys)

            toDelete.forEach { gId ->
                items.find { it.group.id == gId }?.group?.let { scheduler.cancel(it) }
            }
            toUpdate.forEach { updated ->
                items.find { it.group.id == updated.id }?.group?.let { scheduler.cancel(it) }
                if (updated.isEnabled) scheduler.schedule(updated)
            }
            repository.reorganizeAlarms(
                groupIdsToDelete = toDelete,
                groupsToUpdate   = toUpdate,
                groupsToInsert   = emptyList(),
            )
            exitMultiSelect()
        }
    }

    fun moveSelectedToGroup(targetGroupId: Long) {
        val state = _uiState.value
        val ms    = state.multiSelectState
        val items = state.items
        viewModelScope.launch {
            val effectiveKeys  = getEffectiveAlarmKeys(items, ms)
            // Only move alarms that don't already belong to the target group
            val sourceKeys     = effectiveKeys.filter { it.groupId != targetGroupId }.toSet()

            // Collect alarm minutes from source keys
            val timesToMove = sourceKeys
                .sortedWith(compareBy({ it.groupId }, { it.alarmIndex }))
                .mapNotNull { key ->
                    val item = items.find { it.group.id == key.groupId } ?: return@mapNotNull null
                    val allTimes = item.group.computeAlarmMinutes()
                    if (item.isSingleAlarm) allTimes.firstOrNull()
                    else allTimes.getOrNull(key.alarmIndex)
                }

            val targetItem    = items.find { it.group.id == targetGroupId } ?: return@launch
            val targetGroup   = targetItem.group
            val mergedTimes   = (targetGroup.computeAlarmMinutes() + timesToMove).distinct().sorted()
            val updatedTarget = targetGroup.copy(alarmTimesOverride = mergedTimes, enabledAlarmsMask = -1L)

            val sourceItems = items.filter { it.group.id != targetGroupId }
            val (toDelete, toUpdateSources) = computeGroupChanges(sourceItems, sourceKeys)

            toDelete.forEach { gId ->
                items.find { it.group.id == gId }?.group?.let { scheduler.cancel(it) }
            }
            toUpdateSources.forEach { updated ->
                items.find { it.group.id == updated.id }?.group?.let { scheduler.cancel(it) }
            }
            scheduler.cancel(targetGroup)

            repository.reorganizeAlarms(
                groupIdsToDelete = toDelete,
                groupsToUpdate   = toUpdateSources + updatedTarget,
                groupsToInsert   = emptyList(),
            )

            toUpdateSources.forEach { updated ->
                if (updated.isEnabled) scheduler.schedule(updated)
            }
            repository.getById(targetGroupId)?.let { fresh ->
                if (fresh.isEnabled) scheduler.schedule(fresh)
            }
            exitMultiSelect()
        }
    }

    fun createGroupFromSelected(label: String, dayPattern: DayPattern) {
        val state = _uiState.value
        val ms    = state.multiSelectState
        val items = state.items
        viewModelScope.launch {
            val effectiveKeys = getEffectiveAlarmKeys(items, ms)

            val sortedTimes = effectiveKeys
                .sortedWith(compareBy({ it.groupId }, { it.alarmIndex }))
                .mapNotNull { key ->
                    val item = items.find { it.group.id == key.groupId } ?: return@mapNotNull null
                    val allTimes = item.group.computeAlarmMinutes()
                    if (item.isSingleAlarm) allTimes.firstOrNull()
                    else allTimes.getOrNull(key.alarmIndex)
                }
                .distinct()
                .sorted()

            if (sortedTimes.isEmpty()) return@launch

            val newGroup = AlarmGroup(
                label            = label,
                startTime        = LocalTime.of(sortedTimes.first() / 60, sortedTimes.first() % 60),
                endTime          = LocalTime.of(sortedTimes.last() / 60, sortedTimes.last() % 60),
                incrementMinutes = 60,
                dayPattern       = dayPattern,
                isEnabled        = true,
                alarmTimesOverride = sortedTimes,
            )

            val (toDelete, toUpdate) = computeGroupChanges(items, effectiveKeys)

            toDelete.forEach { gId ->
                items.find { it.group.id == gId }?.group?.let { scheduler.cancel(it) }
            }
            toUpdate.forEach { updated ->
                items.find { it.group.id == updated.id }?.group?.let { scheduler.cancel(it) }
            }

            val newIds = repository.reorganizeAlarms(
                groupIdsToDelete = toDelete,
                groupsToUpdate   = toUpdate,
                groupsToInsert   = listOf(newGroup),
            )

            toUpdate.forEach { updated ->
                if (updated.isEnabled) scheduler.schedule(updated)
            }
            newIds.firstOrNull()?.let { newId ->
                repository.getById(newId)?.let { fresh ->
                    if (fresh.isEnabled) scheduler.schedule(fresh)
                }
            }
            exitMultiSelect()
        }
    }
}

// ── Private helpers ───────────────────────────────────────────────────────────

/**
 * Builds the complete set of (groupId, alarmIndex) pairs that are "effectively selected",
 * unifying fully-selected groups (including single-alarm groups with no sub-rows) and
 * individually selected alarm keys.
 */
private fun getEffectiveAlarmKeys(
    items: List<GroupListItemUiState>,
    ms: MultiSelectState,
): Set<AlarmKey> {
    val keys = ms.selectedAlarmKeys.toMutableSet()
    // Single-alarm groups have no alarm rows so they never appear in selectedAlarmKeys;
    // add their implicit AlarmKey(groupId, 0) here so operations include them.
    ms.selectedGroupIds.forEach { gId ->
        val item = items.find { it.group.id == gId } ?: return@forEach
        if (item.isSingleAlarm) keys.add(AlarmKey(gId, 0))
    }
    return keys
}

/**
 * Given the set of alarm keys to operate on, determines which groups should be deleted
 * entirely and which should be updated with fewer alarms remaining.
 */
private fun computeGroupChanges(
    items: List<GroupListItemUiState>,
    effectiveKeys: Set<AlarmKey>,
): Pair<List<Long>, List<AlarmGroup>> {
    val toDelete = mutableListOf<Long>()
    val toUpdate = mutableListOf<AlarmGroup>()

    effectiveKeys.map { it.groupId }.toSet().forEach { gId ->
        val item  = items.find { it.group.id == gId } ?: return@forEach
        val group = item.group

        if (item.isSingleAlarm) {
            toDelete.add(gId)
            return@forEach
        }

        val removedIndices = effectiveKeys.filter { it.groupId == gId }.map { it.alarmIndex }.toSet()
        val allTimes       = group.computeAlarmMinutes()
        val keptIndices    = allTimes.indices.filter { it !in removedIndices }
        val remainingTimes = keptIndices.map { allTimes[it] }

        if (remainingTimes.isEmpty()) {
            toDelete.add(gId)
        } else {
            toUpdate.add(
                group.copy(
                    alarmTimesOverride = remainingTimes,
                    enabledAlarmsMask  = compactEnabledMask(group.enabledAlarmsMask, allTimes.size, keptIndices),
                )
            )
        }
    }
    return toDelete to toUpdate
}

/** Re-numbers the enabled-alarm bitmask after some alarm slots have been removed. */
private fun compactEnabledMask(oldMask: Long, totalOldCount: Int, keptOldIndices: List<Int>): Long {
    if (oldMask == -1L) return -1L
    var newMask = 0L
    keptOldIndices.forEachIndexed { newIdx, oldIdx ->
        if (oldMask and (1L shl oldIdx) != 0L) newMask = newMask or (1L shl newIdx)
    }
    return newMask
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

    snoozed.forEach { s ->
        if (s.snoozeUntilMillis > now.toInstant().toEpochMilli()) {
            val candidate = s.snoozeUntilMillis
            if (best == null || candidate < best!!.first) {
                best = candidate to NextAlarmUiState(
                    label         = s.label,
                    timeMinutes   = s.originalAlarmTimeMinutes,
                    triggerMillis = candidate,
                )
            }
        }
    }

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
                        label         = group.label.ifBlank { group.startTime.toString() },
                        timeMinutes   = timeMinutes,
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
                             index       = index,
                             timeMinutes = minutes,
                             isEnabled   = group.isAlarmEnabled(index),
                         )
                     },
            isSingleAlarm     = group.isSingleAlarm,
            hasSnoozedAlarm   = group.id in snoozedGroupIds,
            isSnoozedForToday = group.isSnoozedForToday,
        )
    }
