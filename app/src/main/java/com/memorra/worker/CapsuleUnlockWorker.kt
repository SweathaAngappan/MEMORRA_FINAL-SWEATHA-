package com.memorra.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.memorra.data.repository.MemoryRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class CapsuleUnlockWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repo: MemoryRepository
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val capsuleId = inputData.getLong("capsule_id", -1)
        if (capsuleId == -1L) return Result.failure()

        repo.unlockCapsule(capsuleId)

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "capsule_unlock"
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Capsule Unlocks", NotificationManager.IMPORTANCE_HIGH)
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("🎉 A Memory Capsule Unlocked!")
            .setContentText("One of your time-locked memories is now ready to open.")
            .setAutoCancel(true)
            .build()

        nm.notify(capsuleId.toInt(), notification)
        return Result.success()
    }
}
