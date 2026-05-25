package com.cdsar.alarmclock.domain.usecase

import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import javax.inject.Inject

class DeleteAlarmGroupUseCase @Inject constructor(
    private val repository: AlarmGroupRepository,
) {
    suspend operator fun invoke(id: Long): Result<Unit> = runCatching {
        repository.delete(id)
    }
}
