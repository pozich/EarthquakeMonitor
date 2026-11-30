package com.poz.earthquakemonitor.work

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.poz.earthquakemonitor.EarthquakeApp
import java.util.concurrent.TimeUnit

// Фоновая задача: раз в час перезагружает данные USGS с текущими фильтрами из DataStore.
class RefreshWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as EarthquakeApp).container
        val settings = container.settingsRepository.current()
        return try {
            val count = container.earthquakeRepository.refresh(
                minMagnitude = settings.minMagnitude.toDouble(),
                range = settings.dateRange,
            )
            Log.i(TAG, "Фоновое обновление: получено $count событий")
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Фоновое обновление не удалось", e)
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        private const val TAG = "RefreshWorker"
        private const val WORK_NAME = "earthquake_refresh"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<RefreshWorker>(1, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
