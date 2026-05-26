package com.cdsar.alarmclock.domain.repository

import com.cdsar.alarmclock.domain.model.AlarmGroup
import kotlinx.coroutines.flow.Flow

interface AlarmGroupRepository {

    /** Emits the full list whenever any group changes. */
    fun observeAll(): Flow<List<AlarmGroup>>

    /** Emits only enabled groups whenever any group changes. */
    fun observeEnabled(): Flow<List<AlarmGroup>>

    suspend fun getById(id: Long): AlarmGroup?

    /**
     * Inserts when [group].id == 0; updates otherwise.
     * Returns the persisted row ID in both cases.
     */
    suspend fun save(group: AlarmGroup): Long

    suspend fun delete(id: Long)

    /**
     * Deletes, updates, and inserts groups atomically in a single Room transaction.
     * Returns the auto-generated IDs of newly inserted groups (in insertion order).
     */
    suspend fun reorganizeAlarms(
        groupIdsToDelete: List<Long>,
        groupsToUpdate: List<AlarmGroup>,
        groupsToInsert: List<AlarmGroup>,
    ): List<Long>
}
