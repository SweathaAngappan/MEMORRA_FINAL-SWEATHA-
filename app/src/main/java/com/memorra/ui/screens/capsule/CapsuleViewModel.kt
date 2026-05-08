package com.memorra.ui.screens.capsule

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.memorra.data.local.entity.Capsule
import com.memorra.data.local.entity.Memory
import com.memorra.data.repository.MemoryRepository
import com.memorra.worker.CapsuleReminderWorker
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
            val memory = repo.getMemoryById(memoryId)
            scheduleWork(capsuleId, unlockAt, memory?.title ?: "Memory")
        }
    }

    fun createCapsuleWithMemory(memory: Memory, unlockAt: Long) {
        viewModelScope.launch {
            val memoryId = repo.insertMemory(memory)
            val capsuleId = repo.insertCapsule(Capsule(memoryId = memoryId, unlockAt = unlockAt))
            scheduleWork(capsuleId, unlockAt, memory.title)
        }
    }

    private fun scheduleWork(capsuleId: Long, unlockAt: Long, title: String) {
        val now = System.currentTimeMillis()
        val delay = unlockAt - now
        
        if (delay > 0) {
            // Schedule Unlock
            val unlockData = Data.Builder().putLong("capsule_id", capsuleId).build()
            val unlockRequest = OneTimeWorkRequestBuilder<CapsuleUnlockWorker>()
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .setInputData(unlockData)
                .addTag("capsule_unlock_$capsuleId")
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "unlock_$capsuleId",
                ExistingWorkPolicy.REPLACE,
                unlockRequest
            )

            // Schedule Reminder (24 hours before)
            val reminderDelay = delay - TimeUnit.HOURS.toMillis(24)
            if (reminderDelay > 0) {
                val reminderData = Data.Builder()
                    .putLong("capsule_id", capsuleId)
                    .putString("memory_title", title)
                    .build()
                val reminderRequest = OneTimeWorkRequestBuilder<CapsuleReminderWorker>()
                    .setInitialDelay(reminderDelay, TimeUnit.MILLISECONDS)
                    .setInputData(reminderData)
                    .addTag("capsule_reminder_$capsuleId")
                    .build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    "reminder_$capsuleId",
                    ExistingWorkPolicy.REPLACE,
                    reminderRequest
                )
            }
        }
    }

    fun unlockCapsule(capsuleId: Long) {
        viewModelScope.launch { repo.unlockCapsule(capsuleId) }
    }
}
