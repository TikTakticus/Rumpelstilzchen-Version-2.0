package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class GeocodingResponse(
    @Json(name = "results") val results: List<GeocodingResult>? = null
)

data class GeocodingResult(
    @Json(name = "id") val id: Long? = 0,
    @Json(name = "name") val name: String,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "country") val country: String? = null,
    @Json(name = "country_code") val countryCode: String? = null,
    @Json(name = "admin1") val admin1: String? = null,
    @Json(name = "elevation") val elevation: Double? = 0.0,
    @Json(name = "timezone") val timezone: String? = "UTC",
    @Json(name = "population") val population: Long? = 0
)

data class ForecastResponse(
    @Json(name = "current") val current: CurrentTelemetryDto? = null
)

data class CurrentTelemetryDto(
    @Json(name = "time") val time: String? = null,
    @Json(name = "temperature_2m") val temperature2m: Double? = 0.0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double? = 0.0,
    @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int? = 0,
    @Json(name = "surface_pressure") val surfacePressure: Double? = 1013.25,
    @Json(name = "cloud_cover") val cloudCover: Int? = 0,
    @Json(name = "wind_speed_10m") val windSpeed10m: Double? = 0.0,
    @Json(name = "wind_direction_10m") val windDirection10m: Int? = 0,
    @Json(name = "wind_gusts_10m") val windGusts10m: Double? = 0.0,
    @Json(name = "is_day") val isDay: Int? = 1,
    @Json(name = "weather_code") val weatherCode: Int? = 0,
    @Json(name = "precipitation") val precipitation: Double? = 0.0
)

interface OpenMeteoService {
    @GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun searchCity(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "en",
        @Query("format") format: String = "json"
    ): GeocodingResponse

    @GET("https://api.open-meteo.com/v1/forecast")
    suspend fun getAtmosphericTelemetry(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") currentFields: String = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,cloud_cover,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m",
        @Query("wind_speed_unit") windUnit: String = "kmh"
    ): ForecastResponse
}

object OpenMeteoClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val service: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoService::class.java)
    }
}
