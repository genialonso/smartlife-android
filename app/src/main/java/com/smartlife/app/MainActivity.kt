package com.smartlife.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.smartlife.app.ui.DeviceListScreen
import com.smartlife.app.ui.SettingsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showSettings by remember { mutableStateOf(false) }
            if (showSettings) {
                SettingsScreen(onBack = { showSettings = false })
            } else {
                DeviceListScreen(onOpenSettings = { showSettings = true })
            }
        }
    }
}
