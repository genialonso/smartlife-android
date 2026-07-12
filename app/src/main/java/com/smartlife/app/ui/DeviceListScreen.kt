package com.smartlife.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.stringPreferencesKey
import com.smartlife.app.api.ApiService
import com.smartlife.app.data.*
import com.smartlife.app.dataStore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceListScreen(
    onOpenSettings: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val urlKey = stringPreferencesKey("backend_url")

    val savedUrl = remember { context.dataStore.data.map { it[urlKey] ?: "" } }
        .collectAsState(initial = "")

    var devices by remember { mutableStateOf<List<Device>>(emptyList()) }
    var sensors by remember { mutableStateOf<List<SensorData>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    fun loadData(url: String) {
        if (url.isBlank()) return
        scope.launch {
            try {
                loading = true
                val api = ApiService.create(url)
                devices = api.getDevices().devices
                sensors = api.getSensors().sensors
                error = null
            } catch (e: Exception) {
                error = e.message ?: "Error desconocido"
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(savedUrl.value) {
        loadData(savedUrl.value)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SmartLife + Tapo") },
                actions = {
                    TextButton(onClick = onOpenSettings) { Text("Config") }
                    TextButton(onClick = { loadData(savedUrl.value) }) { Text("Refrescar") }
                }
            )
        }
    ) { padding ->
        if (savedUrl.value.isBlank()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Configura la URL del backend")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onOpenSettings) { Text("Ir a Configuración") }
                }
            }
            return@Scaffold
        }

        if (loading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (error != null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Error: $error", color = Color.Red)
            }
            return@Scaffold
        }

        Column(Modifier.fillMaxSize().padding(padding)) {
            // Sensors section
            if (sensors.isNotEmpty()) {
                Text(
                    "Sensores",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                sensors.forEach { s ->
                    if (s.error != null) {
                        Text("${s.name}: Error", Modifier.padding(horizontal = 16.dp), color = Color.Red)
                    } else if (s.temperature != null) {
                        Text(
                            "${s.name}: ${"%.1f".format(s.temperature)}C - ${s.humidity}% HR",
                            Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                        )
                    } else {
                        Text("${s.name}: Boton", Modifier.padding(horizontal = 16.dp))
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
            }

            // Devices section
            Text(
                "Dispositivos",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            LazyColumn {
                itemsIndexed(devices) { _, d ->
                    DeviceCard(d, savedUrl.value)
                }
            }
        }
    }
}

@Composable
fun DeviceCard(device: Device, baseUrl: String) {
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<DeviceStatus?>(null) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(device.id) {
        try {
            loading = true
            val api = ApiService.create(baseUrl)
            status = api.getDeviceStatus(device.id)
        } catch (_: Exception) { }
        finally { loading = false }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(device.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${device.eco.uppercase()} - ${device.model}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (device.switches != null && status?.switches != null) {
                    Text(
                        device.switches.joinToString(" | ") { sw ->
                            val v = status.switches[sw.dps.toString()]
                            "${sw.code}: ${if (v?.value == true) "ON" else "OFF"}"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (status?.power_w != null) {
                    Text("${status.power_w}W", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (device.model != "H100") {
                Switch(
                    checked = status?.on == true,
                    onCheckedChange = { on ->
                        scope.launch {
                            try {
                                val api = ApiService.create(baseUrl)
                                if (on) api.turnOn(device.id)
                                else api.turnOff(device.id)
                                status = api.getDeviceStatus(device.id)
                            } catch (_: Exception) { }
                        }
                    },
                    enabled = !loading
                )
            }
        }
    }
}
