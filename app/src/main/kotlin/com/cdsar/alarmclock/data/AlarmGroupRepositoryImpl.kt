package com.cdsar.alarmclock.data

import com.cdsar.alarmclock.domain.model.AlarmGroup
import com.cdsar.alarmclock.domain.model.DayPattern
import com.cdsar.alarmclock.domain.repository.AlarmGroupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalTime
import javax.inject.Inject

class AlarmGroupRepositoryImpl @Inject constructor(
    private val dao: AlarmGroupDao,
) : AlarmGroupRepository {

    override fun observeAll(): Flow<List<AlarmGroup>> =
        dao.observeAll().map { list -> list.map(AlarmGroupEntity::toDomain) }

    override fun observeEnabled(): Flow<List<AlarmGroup>> =
        dao.observeEnabled().map { list -> list.map(AlarmGroupEntity::toDomain) }

    override suspend fun getById(id: Long): AlarmGroup? =
        dao.getById(id)?.toDomain()

    override suspend fun save(group: AlarmGroup): Long {
        val entity = group.toEntity()
        return if (entity.id == 0L) {
            dao.insert(entity)
        } else {
            dao.update(entity)
            entity.id
        }
    }

    override suspend fun delete(id: Long) = dao.deleteById(id)

    override suspend fun reorganizeAlarms(
        groupIdsToDelete: List<Long>,
        groupsToUpdate: List<AlarmGroup>,
        groupsToInsert: List<AlarmGroup>,
    ): List<Long> = dao.applyAlarmReorganization(
        groupIdsToDelete = groupIdsToDelete,
        groupsToUpdate = groupsToUpdate.map { it.toEntity() },
        groupsToInsert = groupsToInsert.map { it.toEntity() },
    )
}

// ── Mapping ──────────────────────────────────────────────────────────────────

private fun AlarmGroupEntity.toDomain() = AlarmGroup(
    id = id,
    label = label,
    startTime = LocalTime.of(startTime / 60, startTime % 60),
    endTime = LocalTime.of(endTime / 60, endTime % 60),
    incrementMinutes = incrementMinutes,
    dayPattern = DayPattern(dayPattern),
    isEnabled = isEnabled,
    enabledAlarmsMask = enabledAlarmsMask,
    alarmTimesOverride = alarmTimesOverride.toOverrideList(),
    isSingleAlarm = isSingleAlarm,
    ringtoneUri = ringtoneUri,
    isSnoozedForToday = isSnoozedForToday,
    resumeAtMidnight = resumeAtMidnight,
)

private fun AlarmGroup.toEntity() = AlarmGroupEntity(
    id = id,
    label = label,
    startTime = startTime.hour * 60 + startTime.minute,
    endTime = endTime.hour * 60 + endTime.minute,
    incrementMinutes = incrementMinutes,
    dayPattern = dayPattern.bits,
    isEnabled = isEnabled,
    enabledAlarmsMask = enabledAlarmsMask,
    alarmTimesOverride = alarmTimesOverride.toOverrideString(),
    isSingleAlarm = isSingleAlarm,
    ringtoneUri = ringtoneUri,
    isSnoozedForToday = isSnoozedForToday,
    resumeAtMidnight = resumeAtMidnight,
)

private fun String.toOverrideList(): List<Int> =
    if (isBlank()) emptyList() else split(",").map { it.trim().toInt() }

private fun List<Int>.toOverrideString(): String = joinToString(",")
