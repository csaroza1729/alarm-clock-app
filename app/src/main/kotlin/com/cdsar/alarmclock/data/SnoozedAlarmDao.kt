package com.cdsar.alarmclock.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SnoozedAlarmDao {
    @Insert
    suspend fun insert(alarm: SnoozedAlarmEntity): Long

    @Query("SELECT * FROM snoozed_alarms ORDER BY snooze_until_millis ASC")
    fun observeAll(): Flow<List<SnoozedAlarmEntity>>

    @Query("SELECT * FROM snoozed_alarms WHERE group_id = :groupId")
    suspend fun getByGroupId(groupId: Long): List<SnoozedAlarmEntity>

    @Query("DELETE FROM snoozed_alarms WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM snoozed_alarms WHERE snooze_until_millis < :beforeMillis")
    suspend fun deleteExpired(beforeMillis: Long)
}
