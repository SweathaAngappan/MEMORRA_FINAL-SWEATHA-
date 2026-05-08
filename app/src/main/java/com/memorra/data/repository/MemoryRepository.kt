package com.memorra.data.repository

import com.memorra.data.local.dao.CapsuleDao
import com.memorra.data.local.dao.MemoryDao
import com.memorra.data.local.dao.UserDao
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.data.local.entity.User
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

@Singleton
class MemoryRepository @Inject constructor(
    private val memoryDao: MemoryDao,
    private val capsuleDao: CapsuleDao,
    private val userDao: UserDao
) {
    fun getAllMemories(): Flow<List<Memory>> = memoryDao.getAllMemories()
    fun getRecentMemories(limit: Int = 5): Flow<List<Memory>> = memoryDao.getRecentMemories(limit)
    fun getGeotaggedMemories(): Flow<List<Memory>> = memoryDao.getGeotaggedMemories()
    fun getAllCapsules(): Flow<List<Capsule>> = capsuleDao.getAllCapsules()

    suspend fun insertMemory(memory: Memory): Long = memoryDao.insertMemory(memory)
    suspend fun getMemoryById(id: Long): Memory? = memoryDao.getMemoryById(id)
    suspend fun deleteMemory(memory: Memory) = memoryDao.deleteMemory(memory)
    suspend fun updateMemory(memory: Memory) = memoryDao.updateMemory(memory)

    suspend fun insertCapsule(capsule: Capsule): Long = capsuleDao.insertCapsule(capsule)
    suspend fun getCapsuleForMemory(memoryId: Long): Capsule? = capsuleDao.getCapsuleForMemory(memoryId)
    suspend fun unlockCapsule(id: Long) = capsuleDao.unlockCapsule(id)
    suspend fun getDueCapsules(): List<Capsule> = capsuleDao.getDueCapsules()

    // User Profile methods
    fun getUser(): Flow<User?> = userDao.getUser()
    suspend fun saveUser(user: User) = userDao.insertUser(user)

    suspend fun getNearbyMemories(lat: Double, lng: Double, radiusMeters: Double = 200.0): List<Memory> {
        return memoryDao.getAllGeotaggedMemoriesOnce().filter { memory ->
            memory.latitude != null && memory.longitude != null &&
                    haversineDistance(lat, lng, memory.latitude, memory.longitude) <= radiusMeters
        }
    }

    suspend fun getBlindSpots(): List<Pair<Double, Double>> {
        val memories = memoryDao.getAllGeotaggedMemoriesOnce()
        if (memories.size < 3) return emptyList()
        val clusterCenters = mutableListOf<Pair<Double, Double>>()
        val visited = mutableSetOf<Int>()
        memories.forEachIndexed { i, m ->
            if (i !in visited && m.latitude != null && m.longitude != null) {
                val cluster = memories.filterIndexed { j, other ->
                    j != i && other.latitude != null && other.longitude != null &&
                            haversineDistance(m.latitude, m.longitude, other.latitude!!, other.longitude!!) < 500.0
                }
                if (cluster.isEmpty()) {
                    clusterCenters.add(Pair(m.latitude, m.longitude))
                    visited.add(i)
                }
            }
        }
        return clusterCenters.take(5)
    }

    private fun haversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return R * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
