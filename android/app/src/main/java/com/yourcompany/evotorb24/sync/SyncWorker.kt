package com.yourcompany.evotorb24.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yourcompany.evotorb24.data.network.SyncRepository

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val repo = SyncRepository(applicationContext)
            // 1. Отправляем несинхронизированные данные в Б24
            repo.syncAll()
            // 2. Получаем изменения из Б24 (через очередь вебхуков)
            repo.fetchB24Changes()
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
