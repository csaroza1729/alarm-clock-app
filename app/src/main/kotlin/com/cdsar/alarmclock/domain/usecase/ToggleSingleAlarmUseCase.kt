package com.cdsar.alarmclock.domain.usecase

import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import javax.inject.Inject

class ToggleSingleAlarmUseCase @Inject constructor(
    private val repository: AlarmGroupRepository,
) {
    suspend operator fun invoke(groupId: Long, alarmIndex: Int): Result<AlarmGroup> = runCatching {
        val group = repository.getById(groupId) ?: error("Group $groupId not found")
        val updated = group.withAlarmToggled(alarmIndex)
        repository.save(updated)
        updated
    }
}
