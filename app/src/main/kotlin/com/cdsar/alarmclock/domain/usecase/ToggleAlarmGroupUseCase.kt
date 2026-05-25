package com.cdsar.alarmclock.domain.usecase

import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import javax.inject.Inject

class ToggleAlarmGroupUseCase @Inject constructor(
    private val repository: AlarmGroupRepository,
) {
    /**
     * Flips the [isEnabled] flag of the group identified by [id].
     * Fails with [IllegalArgumentException] if no group with that ID exists.
     */
    suspend operator fun invoke(id: Long): Result<Unit> = runCatching {
        val group = requireNotNull(repository.getById(id)) {
            "AlarmGroup with id=$id not found"
        }
        repository.save(group.copy(isEnabled = !group.isEnabled))
        Unit
    }
}
