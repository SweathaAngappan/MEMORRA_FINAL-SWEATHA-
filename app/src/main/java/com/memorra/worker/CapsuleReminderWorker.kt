package com.memorra.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class CapsuleReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val capsuleId = inputData.getLong("capsule_id", -1)
        val memoryTitle = inputData.getString("memory_title") ?: "A memory"
        
        if (capsuleId == -1L) return Result.failure()

        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "capsule_reminder"
        nm.createNotificationChannel(
            NotificationChannel(channelId, "Capsule Reminders", NotificationManager.IMPORTANCE_DEFAULT)
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("⏳ Upcoming Unlock")
            .setContentText("'$memoryTitle' capsule will unlock in 24 hours!")
            .setAutoCancel(true)
            .build()

        nm.notify(capsuleId.toInt() + 10000, notification)
        return Result.success()
    }
}
