package com.memorra.ui.screens.capsule

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.data.repository.MemoryRepository
import com.memorra.worker.CapsuleUnlockWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class CapsuleViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: MemoryRepository
) : ViewModel() {

    val capsules: StateFlow<List<Capsule>> = repo.getAllCapsules()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<Memory>> = repo.getAllMemories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun createCapsule(memoryId: Long, unlockAt: Long) {
        viewModelScope.launch {
            val capsuleId = repo.insertCapsule(Capsule(memoryId = memoryId, unlockAt = unlockAt))
            scheduleUnlockWork(capsuleId, unlockAt)
        }
    }

    fun createCapsuleWithMemory(memory: Memory, unlockAt: Long) {
        viewModelScope.launch {
            val memoryId = repo.insertMemory(memory)
            val capsuleId = repo.insertCapsule(Capsule(memoryId = memoryId, unlockAt = unlockAt))
            scheduleUnlockWork(capsuleId, unlockAt)
        }
    }

    private fun scheduleUnlockWork(capsuleId: Long, unlockAt: Long) {
        val delay = unlockAt - System.currentTimeMillis()
        if (delay <= 0) return
        val data = Data.Builder().putLong("capsule_id", capsuleId).build()
        val request = OneTimeWorkRequestBuilder<CapsuleUnlockWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .addTag("capsule_$capsuleId")
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }

    fun unlockCapsule(capsuleId: Long) {
        viewModelScope.launch { repo.unlockCapsule(capsuleId) }
    }
}
