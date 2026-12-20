package com.sysdesign.app.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.sysdesign.app.container
import com.sysdesign.app.data.model.Settings
import java.util.concurrent.TimeUnit

/** Pushes progress to the Neon-backed server when a network is available. */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = applicationContext.container.store.state.value.settings
        if (!settings.syncConfigured()) return Result.success()
        return if (applicationContext.container.repository.sync().isSuccess) Result.success()
        else if (runAttemptCount < 5) Result.retry() else Result.failure()
    }

    companion object {
        private const val PERIODIC = "sync-periodic"
        private const val SOON = "sync-soon"

        private val constraints = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

        private fun Settings.syncConfigured() = serverUrl.isNotBlank() && apiToken.isNotBlank()

        fun schedulePeriodic(context: Context, settings: Settings) {
            val wm = WorkManager.getInstance(context)
            if (!settings.syncConfigured()) {
                wm.cancelUniqueWork(PERIODIC)
                return
            }
            val request = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build()
            wm.enqueueUniquePeriodicWork(PERIODIC, ExistingPeriodicWorkPolicy.KEEP, request)
        }

        /** Debounced sync shortly after a change (each new change pushes it back). */
        fun scheduleSoon(context: Context, settings: Settings) {
            if (!settings.syncConfigured()) return
            val request = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .setInitialDelay(30, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(SOON, ExistingWorkPolicy.REPLACE, request)
        }
    }
}
