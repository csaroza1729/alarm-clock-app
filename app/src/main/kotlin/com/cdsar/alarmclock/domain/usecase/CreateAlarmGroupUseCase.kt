package com.cdsar.alarmclock.domain.usecase

import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import java.time.LocalTime
import javax.inject.Inject

class CreateAlarmGroupUseCase @Inject constructor(
    private val repository: AlarmGroupRepository,
) {
    /**
     * Validates inputs, builds an [AlarmGroup], and persists it.
     * Returns the generated row ID on success, or a failure wrapping an
     * [IllegalArgumentException] when any validation rule is violated.
     */
    suspend operator fun invoke(
        label: String,
        startTime: LocalTime,
        endTime: LocalTime,
        incrementMinutes: Int,
        dayPattern: DayPattern,
        alarmTimesOverride: List<Int> = emptyList(),
        enabledAlarmsMask: Long = -1L,
        ringtoneUri: String = "",
    ): Result<Long> = runCatching {
        require(label.isNotBlank()) { "Label must not be blank" }
        require(startTime < endTime) { "Start time must be before end time" }
        require(incrementMinutes > 0) { "Increment must be a positive number of minutes" }
        require(!dayPattern.isEmpty()) { "At least one day must be selected" }

        repository.save(
            AlarmGroup(
                label = label.trim(),
                startTime = startTime,
                endTime = endTime,
                incrementMinutes = incrementMinutes,
                dayPattern = dayPattern,
                alarmTimesOverride = alarmTimesOverride,
                enabledAlarmsMask = enabledAlarmsMask,
                ringtoneUri = ringtoneUri,
            )
        )
    }
}
