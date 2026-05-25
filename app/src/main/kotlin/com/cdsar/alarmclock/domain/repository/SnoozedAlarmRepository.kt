package com.cdsar.alarmclock.domain.repository

import com.cdsar.alarmclock.domain.model.SnoozedAlarm
import kotlinx.coroutines.flow.Flow

interface SnoozedAlarmRepository {
    fun observeAll(): Flow<List<SnoozedAlarm>>
    suspend fun save(alarm: SnoozedAlarm): Long
    suspend fun getByGroupId(groupId: Long): List<SnoozedAlarm>
    suspend fun deleteById(id: Long)
    suspend fun deleteExpired()
}
