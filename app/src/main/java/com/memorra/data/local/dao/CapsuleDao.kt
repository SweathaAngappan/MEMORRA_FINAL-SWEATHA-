package com.memorra.data.local.dao

import androidx.room.*
import com.memorra.data.local.entity.Capsule
import kotlinx.coroutines.flow.Flow

@Dao
interface CapsuleDao {
    @Query("SELECT * FROM capsules ORDER BY unlockAt ASC")
    fun getAllCapsules(): Flow<List<Capsule>>

    @Query("SELECT * FROM capsules WHERE memoryId = :memoryId LIMIT 1")
    suspend fun getCapsuleForMemory(memoryId: Long): Capsule?

    @Query("SELECT * FROM capsules WHERE unlockAt <= :now AND isUnlocked = 0")
    suspend fun getDueCapsules(now: Long = System.currentTimeMillis()): List<Capsule>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCapsule(capsule: Capsule): Long

    @Query("UPDATE capsules SET isUnlocked = 1 WHERE id = :id")
    suspend fun unlockCapsule(id: Long)

    @Delete
    suspend fun deleteCapsule(capsule: Capsule)
}
