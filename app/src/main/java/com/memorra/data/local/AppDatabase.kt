package com.memorra.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.memorra.data.local.dao.CapsuleDao
import com.memorra.data.local.dao.MemoryDao
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory

// In AppDatabase.kt
@Database(
    entities = [Memory::class, Capsule::class],
    version = 2, // Bumped from 1
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun capsuleDao(): CapsuleDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE memories ADD COLUMN photoPaths TEXT NOT NULL DEFAULT ''")
            }
        }
    }
}