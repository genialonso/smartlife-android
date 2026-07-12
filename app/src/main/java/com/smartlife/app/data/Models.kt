package com.smartlife.app.data

import com.google.gson.annotations.SerializedName

data class DeviceListResponse(
    val devices: List<Device>
)

data class Device(
    val id: String,
    val name: String,
    val ip: String,
    val model: String,
    val eco: String,
    val switches: List<SwitchInfo>? = null,
    val sensors: List<SensorInfo>? = null
)

data class SwitchInfo(
    val dps: Int,
    val code: String
)

data class SensorInfo(
    val name: String,
    @SerializedName("device_id") val deviceId: String
)

data class DeviceStatus(
    val on: Boolean? = null,
    val switches: Map<String, SwitchValue>? = null,
    val power_w: Double? = null,
    val error: String? = null
)

data class SwitchValue(
    val code: String? = null,
    val value: Any? = null
)

data class SensorsResponse(
    val sensors: List<SensorData>
)

data class SensorData(
    val name: String,
    val temperature: Double? = null,
    val humidity: Int? = null,
    @SerializedName("battery_low") val batteryLow: Boolean? = null,
    val type: String? = null,
    val error: String? = null
)

data class PowerResponse(
    val ok: Boolean? = null,
    val on: Boolean? = null,
    val error: String? = null
)
