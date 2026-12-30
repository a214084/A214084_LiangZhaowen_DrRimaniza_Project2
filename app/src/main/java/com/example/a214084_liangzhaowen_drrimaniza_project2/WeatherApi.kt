package com.example.a214084_liangzhaowen_drrimaniza_project2

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ⭐️ [Project 2 - API 支柱] 使用 Retrofit 连接 Open-Meteo 免费 REST API
// 作用：根据经纬度获取实时温度与湿度，给出补水建议

data class CurrentWeather(
    @SerializedName("temperature_2m") val temperature: Double = 0.0,
    @SerializedName("relative_humidity_2m") val humidity: Int = 0
)

data class WeatherResponse(
    val current: CurrentWeather? = null
)

interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m"
    ): WeatherResponse
}

object WeatherApiClient {
    val service: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}