package com.yourcompany.evotorb24

import android.app.Application
import androidx.work.*
import com.yourcompany.evotorb24.data.db.AppDatabase
import com.yourcompany.evotorb24.sync.SyncWorker
import java.util.concurrent.TimeUnit

class App : Application() {
    val database by lazy { AppDatabase.getInstance(this) }

    override fun onCreate() {
        super.onCreate()
        scheduleSyncWorker()
    }

    private fun scheduleSyncWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(5, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "sync_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            syncRequest
        )
    }
}
