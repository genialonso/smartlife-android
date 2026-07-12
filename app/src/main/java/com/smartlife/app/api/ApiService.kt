package com.smartlife.app.api

import com.smartlife.app.data.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*

interface ApiService {
    @GET("devices")
    suspend fun getDevices(): DeviceListResponse

    @GET("devices/{id}")
    suspend fun getDeviceStatus(@Path("id") deviceId: String): DeviceStatus

    @POST("devices/{id}/on")
    suspend fun turnOn(@Path("id") deviceId: String): PowerResponse

    @POST("devices/{id}/off")
    suspend fun turnOff(@Path("id") deviceId: String): PowerResponse

    @GET("sensors")
    suspend fun getSensors(): SensorsResponse

    companion object {
        fun create(baseUrl: String): ApiService {
            val url = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            return Retrofit.Builder()
                .baseUrl(url)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        }
    }
}
