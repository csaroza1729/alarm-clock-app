package com.cdsar.alarmclock.domain.usecase

import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import java.time.LocalTime
import javax.inject.Inject

class UpdateAlarmGroupUseCase @Inject constructor(
    private val repository: AlarmGroupRepository,
) {
    suspend operator fun invoke(
        id: Long,
        label: String,
        startTime: LocalTime,
        endTime: LocalTime,
        incrementMinutes: Int,
        dayPattern: DayPattern,
        ringtoneUri: String = "",
    ): Result<Unit> = runCatching {
        require(label.isNotBlank()) { "Label must not be blank" }
        require(startTime < endTime) { "Start time must be before end time" }
        require(incrementMinutes > 0) { "Increment must be a positive number of minutes" }
        require(!dayPattern.isEmpty()) { "At least one day must be selected" }

        repository.save(
            AlarmGroup(
                id = id,
                label = label.trim(),
                startTime = startTime,
                endTime = endTime,
                incrementMinutes = incrementMinutes,
                dayPattern = dayPattern,
                // Editing the range invalidates any per-alarm customisations, so clear them.
                alarmTimesOverride = emptyList(),
                enabledAlarmsMask = -1L,
                ringtoneUri = ringtoneUri,
            )
        )
        Unit
    }
}
