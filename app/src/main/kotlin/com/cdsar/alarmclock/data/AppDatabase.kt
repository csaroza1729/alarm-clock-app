package com.cdsar.alarmclock.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [AlarmGroupEntity::class, SnoozedAlarmEntity::class],
    version = 6,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmGroupDao(): AlarmGroupDao
    abstract fun snoozedAlarmDao(): SnoozedAlarmDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE alarm_groups ADD COLUMN enabled_alarms_mask INTEGER NOT NULL DEFAULT -1"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE alarm_groups ADD COLUMN alarm_times_override TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE alarm_groups ADD COLUMN is_single_alarm INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS snoozed_alarms (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        original_alarm_time_minutes INTEGER NOT NULL,
                        snooze_until_millis INTEGER NOT NULL,
                        group_id INTEGER,
                        label TEXT NOT NULL,
                        request_code INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                database.execSQL(
                    "ALTER TABLE alarm_groups ADD COLUMN ringtone_uri TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE alarm_groups ADD COLUMN is_snoozed_for_today INTEGER NOT NULL DEFAULT 0"
                )
                database.execSQL(
                    "ALTER TABLE alarm_groups ADD COLUMN resume_at_midnight INTEGER NOT NULL DEFAULT 0"
                )
            }
        }
    }
}
