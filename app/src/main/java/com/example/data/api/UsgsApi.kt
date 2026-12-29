package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

data class UsgsFeedResponse(
    @Json(name = "features") val features: List<UsgsFeature>? = null
)

data class UsgsFeature(
    @Json(name = "id") val id: String,
    @Json(name = "properties") val properties: UsgsProperties,
    @Json(name = "geometry") val geometry: UsgsGeometry
)

data class UsgsProperties(
    @Json(name = "mag") val mag: Double? = 0.0,
    @Json(name = "place") val place: String? = "Unknown Region",
    @Json(name = "time") val time: Long? = 0L,
    @Json(name = "tsunami") val tsunami: Int? = 0,
    @Json(name = "alert") val alert: String? = "green"
)

data class UsgsGeometry(
    @Json(name = "coordinates") val coordinates: List<Double>? = null // [lon, lat, depth]
)

interface UsgsService {
    @GET("earthquakes/feed/v1.0/summary/all_day.geojson")
    suspend fun getRecentEarthquakes(): UsgsFeedResponse
}

object UsgsClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val service: UsgsService by lazy {
        Retrofit.Builder()
            .baseUrl("https://earthquake.usgs.gov/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(UsgsService::class.java)
    }
}
