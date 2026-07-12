package com.smartlife.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import com.smartlife.app.R
import com.smartlife.app.data.SensorData
import com.smartlife.app.data.Device
import com.smartlife.app.api.ApiService
import androidx.datastore.preferences.core.stringPreferencesKey
import com.smartlife.app.dataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class DeviceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            // The widget content is rendered via the receiver
        }
    }
}

class DeviceWidgetReceiver : android.appwidget.AppWidgetProvider() {
    companion object {
        const val ACTION_TOGGLE = "com.smartlife.app.TOGGLE_DEVICE"
        const val EXTRA_DEVICE_ID = "device_id"
        const val EXTRA_TURN_ON = "turn_on"
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (widgetId in appWidgetIds) {
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (ACTION_TOGGLE == intent.action) {
            val deviceId = intent.getStringExtra(EXTRA_DEVICE_ID) ?: return
            val turnOn = intent.getBooleanExtra(EXTRA_TURN_ON, true)
            val widgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)

            kotlinx.coroutines.runBlocking {
                try {
                    val urlKey = stringPreferencesKey("backend_url")
                    val url = context.dataStore.data.map { it[urlKey] ?: "" }.first()
                    if (url.isNotBlank()) {
                        val api = ApiService.create(url)
                        if (turnOn) api.turnOn(deviceId) else api.turnOff(deviceId)
                    }
                } catch (_: Exception) { }
            }

            if (widgetId >= 0) {
                updateWidget(context, AppWidgetManager.getInstance(context), widgetId)
            }
        }
    }

    private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        kotlinx.coroutines.runBlocking {
            try {
                val urlKey = stringPreferencesKey("backend_url")
                val url = context.dataStore.data.map { it[urlKey] ?: "" }.first()
                if (url.isBlank()) {
                    views.setTextViewText(R.id.widget_text, "Configura el backend")
                    manager.updateAppWidget(widgetId, views)
                    return@runBlocking
                }

                val api = ApiService.create(url)
                val devices = api.getDevices().devices
                val sensors = api.getSensors().sensors

                val sb = StringBuilder()
                for (s in sensors) {
                    if (s.temperature != null) {
                        sb.appendLine("${s.name}: ${"%.1f\u00b0C".format(s.temperature)} ${s.humidity}%")
                    }
                }
                if (sb.isNotEmpty()) sb.appendLine("---")

                for (d in devices) {
                    if (d.model == "H100") continue
                    val status = api.getDeviceStatus(d.id)
                    val on = status.on == true
                    sb.appendLine("${d.name}: ${if (on) "ON" else "OFF"}")
                }

                views.setTextViewText(R.id.widget_text, sb.toString().trimEnd())
            } catch (_: Exception) {
                views.setTextViewText(R.id.widget_text, "Error al cargar")
            }
        }

        manager.updateAppWidget(widgetId, views)
    }
}
