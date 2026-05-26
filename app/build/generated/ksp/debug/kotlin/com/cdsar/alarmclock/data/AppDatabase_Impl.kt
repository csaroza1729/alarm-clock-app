package com.cdsar.alarmclock.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class AppDatabase_Impl : AppDatabase() {
  private val _alarmGroupDao: Lazy<AlarmGroupDao> = lazy {
    AlarmGroupDao_Impl(this)
  }

  private val _snoozedAlarmDao: Lazy<SnoozedAlarmDao> = lazy {
    SnoozedAlarmDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(6,
        "3810528b8eba39b7a6d5f8d48806dc17", "6835012405a0f655cc1bf74174478f4e") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `alarm_groups` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `label` TEXT NOT NULL, `start_time` INTEGER NOT NULL, `end_time` INTEGER NOT NULL, `increment_minutes` INTEGER NOT NULL, `day_pattern` INTEGER NOT NULL, `is_enabled` INTEGER NOT NULL, `enabled_alarms_mask` INTEGER NOT NULL, `alarm_times_override` TEXT NOT NULL, `is_single_alarm` INTEGER NOT NULL, `ringtone_uri` TEXT NOT NULL, `is_snoozed_for_today` INTEGER NOT NULL, `resume_at_midnight` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `snoozed_alarms` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `original_alarm_time_minutes` INTEGER NOT NULL, `snooze_until_millis` INTEGER NOT NULL, `group_id` INTEGER, `label` TEXT NOT NULL, `request_code` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '3810528b8eba39b7a6d5f8d48806dc17')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `alarm_groups`")
        connection.execSQL("DROP TABLE IF EXISTS `snoozed_alarms`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection):
          RoomOpenDelegate.ValidationResult {
        val _columnsAlarmGroups: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAlarmGroups.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("label", TableInfo.Column("label", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("start_time", TableInfo.Column("start_time", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("end_time", TableInfo.Column("end_time", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("increment_minutes", TableInfo.Column("increment_minutes",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("day_pattern", TableInfo.Column("day_pattern", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("is_enabled", TableInfo.Column("is_enabled", "INTEGER", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("enabled_alarms_mask", TableInfo.Column("enabled_alarms_mask",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("alarm_times_override", TableInfo.Column("alarm_times_override",
            "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("is_single_alarm", TableInfo.Column("is_single_alarm", "INTEGER",
            true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("ringtone_uri", TableInfo.Column("ringtone_uri", "TEXT", true, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("is_snoozed_for_today", TableInfo.Column("is_snoozed_for_today",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAlarmGroups.put("resume_at_midnight", TableInfo.Column("resume_at_midnight",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAlarmGroups: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAlarmGroups: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAlarmGroups: TableInfo = TableInfo("alarm_groups", _columnsAlarmGroups,
            _foreignKeysAlarmGroups, _indicesAlarmGroups)
        val _existingAlarmGroups: TableInfo = read(connection, "alarm_groups")
        if (!_infoAlarmGroups.equals(_existingAlarmGroups)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |alarm_groups(com.cdsar.alarmclock.data.AlarmGroupEntity).
              | Expected:
              |""".trimMargin() + _infoAlarmGroups + """
              |
              | Found:
              |""".trimMargin() + _existingAlarmGroups)
        }
        val _columnsSnoozedAlarms: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsSnoozedAlarms.put("id", TableInfo.Column("id", "INTEGER", true, 1, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSnoozedAlarms.put("original_alarm_time_minutes",
            TableInfo.Column("original_alarm_time_minutes", "INTEGER", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSnoozedAlarms.put("snooze_until_millis", TableInfo.Column("snooze_until_millis",
            "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSnoozedAlarms.put("group_id", TableInfo.Column("group_id", "INTEGER", false, 0,
            null, TableInfo.CREATED_FROM_ENTITY))
        _columnsSnoozedAlarms.put("label", TableInfo.Column("label", "TEXT", true, 0, null,
            TableInfo.CREATED_FROM_ENTITY))
        _columnsSnoozedAlarms.put("request_code", TableInfo.Column("request_code", "INTEGER", true,
            0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysSnoozedAlarms: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesSnoozedAlarms: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoSnoozedAlarms: TableInfo = TableInfo("snoozed_alarms", _columnsSnoozedAlarms,
            _foreignKeysSnoozedAlarms, _indicesSnoozedAlarms)
        val _existingSnoozedAlarms: TableInfo = read(connection, "snoozed_alarms")
        if (!_infoSnoozedAlarms.equals(_existingSnoozedAlarms)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |snoozed_alarms(com.cdsar.alarmclock.data.SnoozedAlarmEntity).
              | Expected:
              |""".trimMargin() + _infoSnoozedAlarms + """
              |
              | Found:
              |""".trimMargin() + _existingSnoozedAlarms)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "alarm_groups",
        "snoozed_alarms")
  }

  public override fun clearAllTables() {
    super.performClear(false, "alarm_groups", "snoozed_alarms")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(AlarmGroupDao::class, AlarmGroupDao_Impl.getRequiredConverters())
    _typeConvertersMap.put(SnoozedAlarmDao::class, SnoozedAlarmDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override
      fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>):
      List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun alarmGroupDao(): AlarmGroupDao = _alarmGroupDao.value

  public override fun snoozedAlarmDao(): SnoozedAlarmDao = _snoozedAlarmDao.value
}
