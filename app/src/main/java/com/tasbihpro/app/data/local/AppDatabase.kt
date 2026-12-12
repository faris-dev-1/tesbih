package com.tasbihpro.app.data.local

import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tasbihpro.app.data.model.*

@Database(entities = [DhikrEntity::class, DhikrLogEntity::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dhikrs(): DhikrDao
    abstract fun logs(): DhikrLogDao

    companion object {
        val migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE dhikrs ADD COLUMN completedBoundary INTEGER NOT NULL DEFAULT 0")
            }
        }
        val seed = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) = PresetSeeder.seed(db)
            override fun onOpen(db: SupportSQLiteDatabase) {
                db.execSQL("PRAGMA synchronous=FULL")
            }
        }
    }
}
