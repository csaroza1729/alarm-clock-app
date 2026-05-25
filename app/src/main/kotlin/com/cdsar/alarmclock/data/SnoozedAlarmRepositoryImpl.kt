package com.cdsar.alarmclock.data

import com.cdsar.alarmclock.domain.model.SnoozedAlarm
import com.cdsar.alarmclock.domain.repository.SnoozedAlarmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SnoozedAlarmRepositoryImpl @Inject constructor(
    private val dao: SnoozedAlarmDao,
) : SnoozedAlarmRepository {

    override fun observeAll(): Flow<List<SnoozedAlarm>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun save(alarm: SnoozedAlarm): Long =
        dao.insert(alarm.toEntity())

    override suspend fun getByGroupId(groupId: Long): List<SnoozedAlarm> =
        dao.getByGroupId(groupId).map { it.toDomain() }

    override suspend fun deleteById(id: Long) =
        dao.deleteById(id)

    override suspend fun deleteExpired() =
        dao.deleteExpired(System.currentTimeMillis())
}
