package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

data class IssPositionResponse(
    @Json(name = "name") val name: String? = "iss",
    @Json(name = "id") val id: Long? = 25544,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "altitude") val altitude: Double,
    @Json(name = "velocity") val velocity: Double,
    @Json(name = "visibility") val visibility: String? = "daylight",
    @Json(name = "footprint") val footprint: Double? = 4500.0,
    @Json(name = "timestamp") val timestamp: Long
)

interface SatelliteService {
    @GET("v1/satellites/25544")
    suspend fun getIssTelemetry(): IssPositionResponse
}

object SatelliteClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    val service: SatelliteService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.wheretheiss.at/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(SatelliteService::class.java)
    }
}
