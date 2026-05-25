package com.cdsar.alarmclock.`data`

import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performSuspending
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class SnoozedAlarmDao_Impl(
  __db: RoomDatabase,
) : SnoozedAlarmDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfSnoozedAlarmEntity: EntityInsertAdapter<SnoozedAlarmEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfSnoozedAlarmEntity = object : EntityInsertAdapter<SnoozedAlarmEntity>() {
      protected override fun createQuery(): String =
          "INSERT OR ABORT INTO `snoozed_alarms` (`id`,`original_alarm_time_minutes`,`snooze_until_millis`,`group_id`,`label`,`request_code`) VALUES (nullif(?, 0),?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: SnoozedAlarmEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.originalAlarmTimeMinutes.toLong())
        statement.bindLong(3, entity.snoozeUntilMillis)
        val _tmpGroupId: Long? = entity.groupId
        if (_tmpGroupId == null) {
          statement.bindNull(4)
        } else {
          statement.bindLong(4, _tmpGroupId)
        }
        statement.bindText(5, entity.label)
        statement.bindLong(6, entity.requestCode.toLong())
      }
    }
  }

  public override suspend fun insert(alarm: SnoozedAlarmEntity): Long = performSuspending(__db,
      false, true) { _connection ->
    val _result: Long = __insertAdapterOfSnoozedAlarmEntity.insertAndReturnId(_connection, alarm)
    _result
  }

  public override fun observeAll(): Flow<List<SnoozedAlarmEntity>> {
    val _sql: String = "SELECT * FROM snoozed_alarms ORDER BY snooze_until_millis ASC"
    return createFlow(__db, false, arrayOf("snoozed_alarms")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOriginalAlarmTimeMinutes: Int = getColumnIndexOrThrow(_stmt,
            "original_alarm_time_minutes")
        val _columnIndexOfSnoozeUntilMillis: Int = getColumnIndexOrThrow(_stmt,
            "snooze_until_millis")
        val _columnIndexOfGroupId: Int = getColumnIndexOrThrow(_stmt, "group_id")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfRequestCode: Int = getColumnIndexOrThrow(_stmt, "request_code")
        val _result: MutableList<SnoozedAlarmEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SnoozedAlarmEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOriginalAlarmTimeMinutes: Int
          _tmpOriginalAlarmTimeMinutes =
              _stmt.getLong(_columnIndexOfOriginalAlarmTimeMinutes).toInt()
          val _tmpSnoozeUntilMillis: Long
          _tmpSnoozeUntilMillis = _stmt.getLong(_columnIndexOfSnoozeUntilMillis)
          val _tmpGroupId: Long?
          if (_stmt.isNull(_columnIndexOfGroupId)) {
            _tmpGroupId = null
          } else {
            _tmpGroupId = _stmt.getLong(_columnIndexOfGroupId)
          }
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpRequestCode: Int
          _tmpRequestCode = _stmt.getLong(_columnIndexOfRequestCode).toInt()
          _item =
              SnoozedAlarmEntity(_tmpId,_tmpOriginalAlarmTimeMinutes,_tmpSnoozeUntilMillis,_tmpGroupId,_tmpLabel,_tmpRequestCode)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getByGroupId(groupId: Long): List<SnoozedAlarmEntity> {
    val _sql: String = "SELECT * FROM snoozed_alarms WHERE group_id = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, groupId)
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfOriginalAlarmTimeMinutes: Int = getColumnIndexOrThrow(_stmt,
            "original_alarm_time_minutes")
        val _columnIndexOfSnoozeUntilMillis: Int = getColumnIndexOrThrow(_stmt,
            "snooze_until_millis")
        val _columnIndexOfGroupId: Int = getColumnIndexOrThrow(_stmt, "group_id")
        val _columnIndexOfLabel: Int = getColumnIndexOrThrow(_stmt, "label")
        val _columnIndexOfRequestCode: Int = getColumnIndexOrThrow(_stmt, "request_code")
        val _result: MutableList<SnoozedAlarmEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: SnoozedAlarmEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpOriginalAlarmTimeMinutes: Int
          _tmpOriginalAlarmTimeMinutes =
              _stmt.getLong(_columnIndexOfOriginalAlarmTimeMinutes).toInt()
          val _tmpSnoozeUntilMillis: Long
          _tmpSnoozeUntilMillis = _stmt.getLong(_columnIndexOfSnoozeUntilMillis)
          val _tmpGroupId: Long?
          if (_stmt.isNull(_columnIndexOfGroupId)) {
            _tmpGroupId = null
          } else {
            _tmpGroupId = _stmt.getLong(_columnIndexOfGroupId)
          }
          val _tmpLabel: String
          _tmpLabel = _stmt.getText(_columnIndexOfLabel)
          val _tmpRequestCode: Int
          _tmpRequestCode = _stmt.getLong(_columnIndexOfRequestCode).toInt()
          _item =
              SnoozedAlarmEntity(_tmpId,_tmpOriginalAlarmTimeMinutes,_tmpSnoozeUntilMillis,_tmpGroupId,_tmpLabel,_tmpRequestCode)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun deleteById(id: Long) {
    val _sql: String = "DELETE FROM snoozed_alarms WHERE id = ?"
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

  public override suspend fun deleteExpired(beforeMillis: Long) {
    val _sql: String = "DELETE FROM snoozed_alarms WHERE snooze_until_millis < ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, beforeMillis)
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
