package com.cdsar.alarmclock.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmGroupDao {

    @Query("SELECT * FROM alarm_groups ORDER BY start_time ASC")
    fun observeAll(): Flow<List<AlarmGroupEntity>>

    @Query("SELECT * FROM alarm_groups WHERE is_enabled = 1 ORDER BY start_time ASC")
    fun observeEnabled(): Flow<List<AlarmGroupEntity>>

    @Query("SELECT * FROM alarm_groups WHERE id = :id")
    suspend fun getById(id: Long): AlarmGroupEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(group: AlarmGroupEntity): Long

    @Update
    suspend fun update(group: AlarmGroupEntity)

    @Delete
    suspend fun delete(group: AlarmGroupEntity)

    @Query("DELETE FROM alarm_groups WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Transaction
    suspend fun applyAlarmReorganization(
        groupIdsToDelete: List<Long>,
        groupsToUpdate: List<AlarmGroupEntity>,
        groupsToInsert: List<AlarmGroupEntity>,
    ): List<Long> {
        groupIdsToDelete.forEach { deleteById(it) }
        groupsToUpdate.forEach { update(it) }
        return groupsToInsert.map { insert(it) }
    }
}
