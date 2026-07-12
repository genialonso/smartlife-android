package com.smartlife.app.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.work.*

class WidgetUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val manager = AppWidgetManager.getInstance(applicationContext)
        val ids = manager.getAppWidgetIds(
            android.content.ComponentName(applicationContext, DeviceWidgetReceiver::class.java)
        )
        for (id in ids) {
            val receiver = DeviceWidgetReceiver()
            receiver.onUpdate(applicationContext, manager, intArrayOf(id))
        }
        return Result.success()
    }

    companion object {
        fun schedule(context: Context, intervalSeconds: Int) {
            val request = PeriodicWorkRequestBuilder<WidgetUpdateWorker>(
                intervalSeconds.toLong(),
                java.util.concurrent.TimeUnit.SECONDS
            )
                .setConstraints(Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build())
                .build()

            WorkManager.getInstance(context)
                .enqueueUniquePeriodicWork(
                    "widget_update",
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
        }
    }
}
