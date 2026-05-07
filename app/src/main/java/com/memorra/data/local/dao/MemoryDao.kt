package com.memorra.data.local.dao

import androidx.room.*
import com.memorra.data.local.entity.Memory
import kotlinx.coroutines.flow.Flow

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY createdAt DESC")
    fun getAllMemories(): Flow<List<Memory>>

    @Query("SELECT * FROM memories ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentMemories(limit: Int = 5): Flow<List<Memory>>

    @Query("SELECT * FROM memories WHERE id = :id")
    suspend fun getMemoryById(id: Long): Memory?

    @Query("SELECT * FROM memories WHERE latitude IS NOT NULL AND longitude IS NOT NULL")
    fun getGeotaggedMemories(): Flow<List<Memory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: Memory): Long

    @Update
    suspend fun updateMemory(memory: Memory)

    @Delete
    suspend fun deleteMemory(memory: Memory)

    @Query("SELECT * FROM memories WHERE latitude IS NOT NULL AND longitude IS NOT NULL")
    suspend fun getAllGeotaggedMemoriesOnce(): List<Memory>
}
