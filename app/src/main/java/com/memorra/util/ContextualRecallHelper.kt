package com.memorra.util

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContextualRecallHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val locationHelper: LocationHelper,
    private val repo: com.memorra.data.repository.MemoryRepository
) {
    suspend fun checkAndRecall(): List<com.memorra.data.local.entity.Memory> {
        val loc = locationHelper.getLastLocation() ?: return emptyList()
        return repo.getNearbyMemories(loc.first, loc.second, radiusMeters = 200.0)
    }
}
