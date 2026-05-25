package com.cdsar.alarmclock.domain.usecase

import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import java.time.LocalTime
import javax.inject.Inject

class CreateSingleAlarmUseCase @Inject constructor(
    private val repository: AlarmGroupRepository,
) {
    suspend operator fun invoke(
        label: String,
        time: LocalTime,
        dayPattern: DayPattern,
        ringtoneUri: String = "",
    ): Result<Long> = runCatching {
        require(!dayPattern.isEmpty()) { "At least one day must be selected" }
        repository.save(
            AlarmGroup(
                label            = label.trim(),
                startTime        = time,
                endTime          = time,
                incrementMinutes = 1,
                dayPattern       = dayPattern,
                isSingleAlarm    = true,
                ringtoneUri      = ringtoneUri,
            )
        )
    }
}
