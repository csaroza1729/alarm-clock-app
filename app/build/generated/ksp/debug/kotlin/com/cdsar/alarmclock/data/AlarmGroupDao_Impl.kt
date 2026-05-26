package com.cdsar.alarmclock.`data`

import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AlarmGroupDao_Impl(
  __db: RoomDatabase,
) : AlarmGroupDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfAlarmGroupEntity: EntityInsertAdapter<AlarmGroupEntity>

  private val __deleteAdapterOfAlarmGroupEntity: EntityDeleteOrUpdateAdapter<AlarmGroupEntity>

  private val __updateAdapterOfAlarmGroupEntity: EntityDeleteOrUpdateAdapter<AlarmGroupEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfAlarmGroupEntity = object : EntityInsertAdapter<AlarmGroupEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `alarm_groups` (`id`,`label`,`start_time`,`end_time`,`increment_minutes`,`day_pattern`,`is_enabled`,`enabled_alarms_mask`,`alarm_times_override`,`is_single_alarm`,`ringtone_uri`,`is_snoozed_for_today`,`resume_at_midnight`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AlarmGroupEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.label)
        statement.bindLong(3, entity.startTime.toLong())
        statement.bindLong(4, entity.endTime.toLong())
        statement.bindLong(5, entity.incrementMinutes.toLong())
        statement.bindLong(6, entity.dayPattern.toLong())
        val _tmp: Int = if (entity.isEnabled) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.enabledAlarmsMask)
        statement.bindText(9, entity.alarmTimesOverride)
        val _tmp_1: Int = if (entity.isSingleAlarm) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
        statement.bindText(11, entity.ringtoneUri)
        val _tmp_2: Int = if (entity.isSnoozedForToday) 1 else 0
        statement.bindLong(12, _tmp_2.toLong())
        val _tmp_3: Int = if (entity.resumeAtMidnight) 1 else 0
        statement.bindLong(13, _tmp_3.toLong())
      }
    }
    this.__deleteAdapterOfAlarmGroupEntity = object :
        EntityDeleteOrUpdateAdapter<AlarmGroupEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `alarm_groups` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: AlarmGroupEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfAlarmGroupEntity = object :
        EntityDeleteOrUpdateAdapter<AlarmGroupEntity>() {
      protected override fun createQuery(): String =
          "UPDATE OR ABORT `alarm_groups` SET `id` = ?,`label` = ?,`start_time` = ?,`end_time` = ?,`increment_minutes` = ?,`day_pattern` = ?,`is_enabled` = ?,`enabled_alarms_mask` = ?,`alarm_times_override` = ?,`is_single_alarm` = ?,`ringtone_uri` = ?,`is_snoozed_for_today` = ?,`resume_at_midnight` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: AlarmGroupEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.label)
        statement.bindLong(3, entity.startTime.toLong())
        statement.bindLong(4, entity.endTime.toLong())
        statement.bindLong(5, entity.incrementMinutes.toLong())
        statement.bindLong(6, entity.dayPattern.toLong())
        val _tmp: Int = if (entity.isEnabled) 1 else 0
        statement.bindLong(7, _tmp.toLong())
        statement.bindLong(8, entity.enabledAlarmsMask)
        statement.bindText(9, entity.alarmTimesOverride)
        val _tmp_1: Int = if (entity.isSingleAlarm) 1 else 0
        statement.bindLong(10, _tmp_1.toLong())
        statement.bindText(11, entity.ringtoneUri)
        val _tmp_2: Int = if (entity.isSnoozedForToday) 1 else 0
        statement.bindLong(12, _tmp_2.toLong())
        val _tmp_3: Int = if (entity.resumeAtMidnight) 1 else 0
        statement.bindLong(13, _tmp_3.toLong())
        statement.bindLong(14, entity.id)
      }
    }
  }

  public override suspend fun insert(group: AlarmGroupEntity): Long = performSuspending(__db, false,
      true) { _connection ->
    val _result: Long = __insertAdapterOfAlarmGroupEntity.insertAndReturnId(_connection, group)
    _result
  }

  public override suspend fun delete(group: AlarmGroupEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __deleteAdapterOfAlarmGroupEntity.handle(_connection, group)
  }

  public override suspend fun update(group: AlarmGroupEntity): Unit = performSuspending(__db, false,
      true) { _connection ->
    __updateAdapterOfAlarmGroupEntity.handle(_connection, group)
  }

  public override suspend fun applyAlarmReorganization(
    groupIdsToDelete: List<Long>,
    groupsToUpdate: List<AlarmGroupEntity>,
    groupsToInsert: List<AlarmGroupEntity>,
  ): List<Long> = performInTransactionSuspending(__db) {
    super@AlarmGroupDao_Impl.applyAlarmReorganization(groupIdsToDelete, groupsToUpdate,
        groupsToInsert)
  }

  public override fun observeAll(): Flow<List<AlarmGroupEntity>> {
    val _sql: String = "SELECT * FROM alarm_groups ORDER BY start_time ASC"
    return createFlow(__db, false, arrayOf("alarm_groups")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfStartTime: Int = getColumnIndexOrThrow(_stmt, "start_time")
        val _columnIndexOfEndTime: Int = getColumnIndexOrThrow(_stmt, "end_time")
        val _columnIndexOfIncrementMinutes: Int = getColumnIndexOrThrow(_stmt, "increment_minutes")
        val _columnIndexOfDayPattern: Int = getColumnIndexOrThrow(_stmt, "day_pattern")
        val _columnIndexOfIsEnabled: Int = getColumnIndexOrThrow(_stmt, "is_enabled")
        val _columnIndexOfEnabledAlarmsMask: Int = getColumnIndexOrThrow(_stmt,
            "enabled_alarms_mask")
        val _columnIndexOfAlarmTimesOverride: Int = getColumnIndexOrThrow(_stmt,
            "alarm_times_override")
        val _columnIndexOfIsSingleAlarm: Int = getColumnIndexOrThrow(_stmt, "is_single_alarm")
        val _columnIndexOfRingtoneUri: Int = getColumnIndexOrThrow(_stmt, "ringtone_uri")
        val _columnIndexOfIsSnoozedForToday: Int = getColumnIndexOrThrow(_stmt,
            "is_snoozed_for_today")
        val _columnIndexOfResumeAtMidnight: Int = getColumnIndexOrThrow(_stmt, "resume_at_midnight")
        val _result: MutableList<AlarmGroupEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AlarmGroupEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpStartTime: Int
          _tmpStartTime = _stmt.getLong(_columnIndexOfStartTime).toInt()
          val _tmpEndTime: Int
          _tmpEndTime = _stmt.getLong(_columnIndexOfEndTime).toInt()
          val _tmpIncrementMinutes: Int
          _tmpIncrementMinutes = _stmt.getLong(_columnIndexOfIncrementMinutes).toInt()
          val _tmpDayPattern: Int
          _tmpDayPattern = _stmt.getLong(_columnIndexOfDayPattern).toInt()
          val _tmpIsEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsEnabled).toInt()
          _tmpIsEnabled = _tmp != 0
          val _tmpEnabledAlarmsMask: Long
          _tmpEnabledAlarmsMask = _stmt.getLong(_columnIndexOfEnabledAlarmsMask)
          val _tmpAlarmTimesOverride: String
          _tmpAlarmTimesOverride = _stmt.getText(_columnIndexOfAlarmTimesOverride)
          val _tmpIsSingleAlarm: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsSingleAlarm).toInt()
          _tmpIsSingleAlarm = _tmp_1 != 0
          val _tmpRingtoneUri: String
          _tmpRingtoneUri = _stmt.getText(_columnIndexOfRingtoneUri)
          val _tmpIsSnoozedForToday: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsSnoozedForToday).toInt()
          _tmpIsSnoozedForToday = _tmp_2 != 0
          val _tmpResumeAtMidnight: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfResumeAtMidnight).toInt()
          _tmpResumeAtMidnight = _tmp_3 != 0
          _item =
              AlarmGroupEntity(_tmpId,_tmpLabel,_tmpStartTime,_tmpEndTime,_tmpIncrementMinutes,_tmpDayPattern,_tmpIsEnabled,_tmpEnabledAlarmsMask,_tmpAlarmTimesOverride,_tmpIsSingleAlarm,_tmpRingtoneUri,_tmpIsSnoozedForToday,_tmpResumeAtMidnight)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeEnabled(): Flow<List<AlarmGroupEntity>> {
    val _sql: String = "SELECT * FROM alarm_groups WHERE is_enabled = 1 ORDER BY start_time ASC"
    return createFlow(__db, false, arrayOf("alarm_groups")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfStartTime: Int = getColumnIndexOrThrow(_stmt, "start_time")
        val _columnIndexOfEndTime: Int = getColumnIndexOrThrow(_stmt, "end_time")
        val _columnIndexOfIncrementMinutes: Int = getColumnIndexOrThrow(_stmt, "increment_minutes")
        val _columnIndexOfDayPattern: Int = getColumnIndexOrThrow(_stmt, "day_pattern")
        val _columnIndexOfIsEnabled: Int = getColumnIndexOrThrow(_stmt, "is_enabled")
        val _columnIndexOfEnabledAlarmsMask: Int = getColumnIndexOrThrow(_stmt,
            "enabled_alarms_mask")
        val _columnIndexOfAlarmTimesOverride: Int = getColumnIndexOrThrow(_stmt,
            "alarm_times_override")
        val _columnIndexOfIsSingleAlarm: Int = getColumnIndexOrThrow(_stmt, "is_single_alarm")
        val _columnIndexOfRingtoneUri: Int = getColumnIndexOrThrow(_stmt, "ringtone_uri")
        val _columnIndexOfIsSnoozedForToday: Int = getColumnIndexOrThrow(_stmt,
            "is_snoozed_for_today")
        val _columnIndexOfResumeAtMidnight: Int = getColumnIndexOrThrow(_stmt, "resume_at_midnight")
        val _result: MutableList<AlarmGroupEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: AlarmGroupEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpStartTime: Int
          _tmpStartTime = _stmt.getLong(_columnIndexOfStartTime).toInt()
          val _tmpEndTime: Int
          _tmpEndTime = _stmt.getLong(_columnIndexOfEndTime).toInt()
          val _tmpIncrementMinutes: Int
          _tmpIncrementMinutes = _stmt.getLong(_columnIndexOfIncrementMinutes).toInt()
          val _tmpDayPattern: Int
          _tmpDayPattern = _stmt.getLong(_columnIndexOfDayPattern).toInt()
          val _tmpIsEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsEnabled).toInt()
          _tmpIsEnabled = _tmp != 0
          val _tmpEnabledAlarmsMask: Long
          _tmpEnabledAlarmsMask = _stmt.getLong(_columnIndexOfEnabledAlarmsMask)
          val _tmpAlarmTimesOverride: String
          _tmpAlarmTimesOverride = _stmt.getText(_columnIndexOfAlarmTimesOverride)
          val _tmpIsSingleAlarm: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsSingleAlarm).toInt()
          _tmpIsSingleAlarm = _tmp_1 != 0
          val _tmpRingtoneUri: String
          _tmpRingtoneUri = _stmt.getText(_columnIndexOfRingtoneUri)
          val _tmpIsSnoozedForToday: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsSnoozedForToday).toInt()
          _tmpIsSnoozedForToday = _tmp_2 != 0
          val _tmpResumeAtMidnight: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfResumeAtMidnight).toInt()
          _tmpResumeAtMidnight = _tmp_3 != 0
          _item =
              AlarmGroupEntity(_tmpId,_tmpLabel,_tmpStartTime,_tmpEndTime,_tmpIncrementMinutes,_tmpDayPattern,_tmpIsEnabled,_tmpEnabledAlarmsMask,_tmpAlarmTimesOverride,_tmpIsSingleAlarm,_tmpRingtoneUri,_tmpIsSnoozedForToday,_tmpResumeAtMidnight)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getById(id: Long): AlarmGroupEntity? {
    val _sql: String = "SELECT * FROM alarm_groups WHERE id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfStartTime: Int = getColumnIndexOrThrow(_stmt, "start_time")
        val _columnIndexOfEndTime: Int = getColumnIndexOrThrow(_stmt, "end_time")
        val _columnIndexOfIncrementMinutes: Int = getColumnIndexOrThrow(_stmt, "increment_minutes")
        val _columnIndexOfDayPattern: Int = getColumnIndexOrThrow(_stmt, "day_pattern")
        val _columnIndexOfIsEnabled: Int = getColumnIndexOrThrow(_stmt, "is_enabled")
        val _columnIndexOfEnabledAlarmsMask: Int = getColumnIndexOrThrow(_stmt,
            "enabled_alarms_mask")
        val _columnIndexOfAlarmTimesOverride: Int = getColumnIndexOrThrow(_stmt,
            "alarm_times_override")
        val _columnIndexOfIsSingleAlarm: Int = getColumnIndexOrThrow(_stmt, "is_single_alarm")
        val _columnIndexOfRingtoneUri: Int = getColumnIndexOrThrow(_stmt, "ringtone_uri")
        val _columnIndexOfIsSnoozedForToday: Int = getColumnIndexOrThrow(_stmt,
            "is_snoozed_for_today")
        val _columnIndexOfResumeAtMidnight: Int = getColumnIndexOrThrow(_stmt, "resume_at_midnight")
        val _result: AlarmGroupEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpStartTime: Int
          _tmpStartTime = _stmt.getLong(_columnIndexOfStartTime).toInt()
          val _tmpEndTime: Int
          _tmpEndTime = _stmt.getLong(_columnIndexOfEndTime).toInt()
          val _tmpIncrementMinutes: Int
          _tmpIncrementMinutes = _stmt.getLong(_columnIndexOfIncrementMinutes).toInt()
          val _tmpDayPattern: Int
          _tmpDayPattern = _stmt.getLong(_columnIndexOfDayPattern).toInt()
          val _tmpIsEnabled: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsEnabled).toInt()
          _tmpIsEnabled = _tmp != 0
          val _tmpEnabledAlarmsMask: Long
          _tmpEnabledAlarmsMask = _stmt.getLong(_columnIndexOfEnabledAlarmsMask)
          val _tmpAlarmTimesOverride: String
          _tmpAlarmTimesOverride = _stmt.getText(_columnIndexOfAlarmTimesOverride)
          val _tmpIsSingleAlarm: Boolean
          val _tmp_1: Int
          _tmp_1 = _stmt.getLong(_columnIndexOfIsSingleAlarm).toInt()
          _tmpIsSingleAlarm = _tmp_1 != 0
          val _tmpRingtoneUri: String
          _tmpRingtoneUri = _stmt.getText(_columnIndexOfRingtoneUri)
          val _tmpIsSnoozedForToday: Boolean
          val _tmp_2: Int
          _tmp_2 = _stmt.getLong(_columnIndexOfIsSnoozedForToday).toInt()
          _tmpIsSnoozedForToday = _tmp_2 != 0
          val _tmpResumeAtMidnight: Boolean
          val _tmp_3: Int
          _tmp_3 = _stmt.getLong(_columnIndexOfResumeAtMidnight).toInt()
          _tmpResumeAtMidnight = _tmp_3 != 0
          _result =
              AlarmGroupEntity(_tmpId,_tmpLabel,_tmpStartTime,_tmpEndTime,_tmpIncrementMinutes,_tmpDayPattern,_tmpIsEnabled,_tmpEnabledAlarmsMask,_tmpAlarmTimesOverride,_tmpIsSingleAlarm,_tmpRingtoneUri,_tmpIsSnoozedForToday,_tmpResumeAtMidnight)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: Long) {
    val _sql: String = "DELETE FROM alarm_groups WHERE id = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, id)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
