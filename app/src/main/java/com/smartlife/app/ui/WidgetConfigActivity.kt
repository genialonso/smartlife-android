package com.smartlife.app.ui

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.stringPreferencesKey
import com.smartlife.app.dataStore

class WidgetConfigActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val widgetId = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1) ?: -1

        setContent {
            val context = this
            var interval by remember { mutableIntStateOf(30) }
            val urlKey = stringPreferencesKey("backend_url")

            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Configurar Widget", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(16.dp))
                Text("Intervalo de actualizacion (segundos):")
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = interval.toString(),
                    onValueChange = { interval = it.toIntOrNull() ?: 30 },
                    singleLine = true
                )
                Spacer(Modifier.height(24.dp))
                Button(onClick = {
                    // Save interval preference
                    kotlinx.coroutines.runBlocking {
                        val prefsKey = stringPreferencesKey("widget_interval_$widgetId")
                        context.dataStore.edit { it[prefsKey] = interval.toString() }
                    }
                    val result = Intent().apply {
                        putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    }
                    setResult(RESULT_OK, result)
                    finish()
                }) {
                    Text("Guardar")
                }
            }
        }
    }
}
