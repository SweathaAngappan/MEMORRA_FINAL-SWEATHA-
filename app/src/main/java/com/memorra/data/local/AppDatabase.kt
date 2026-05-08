package com.memorra.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.memorra.data.local.dao.CapsuleDao
import com.memorra.data.local.dao.MemoryDao
import com.memorra.data.local.dao.UserDao
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.data.local.entity.User

@Database(
    entities = [Memory::class, Capsule::class, User::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun memoryDao(): MemoryDao
    abstract fun capsuleDao(): CapsuleDao
    abstract fun userDao(): UserDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE memories ADD COLUMN photoPaths TEXT NOT NULL DEFAULT ''")
            }
        }
        
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE memories ADD COLUMN mood TEXT NOT NULL DEFAULT 'Neutral'")
                database.execSQL("ALTER TABLE memories ADD COLUMN insights TEXT NOT NULL DEFAULT ''")
                database.execSQL("CREATE TABLE IF NOT EXISTS users (id INTEGER NOT NULL PRIMARY KEY, name TEXT NOT NULL, bio TEXT NOT NULL, profilePicturePath TEXT, totalMemories INTEGER NOT NULL)")
            }
        }
    }
}
