package com.cs407.climark.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class WeatherApiResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val daily: DailyData
)

data class DailyData(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    @SerializedName("weather_code")
    val weather_code: List<Int>,
    @SerializedName("precipitation_probability_mean")
    val precipitation_probability_mean: List<Double>,

    // TODO: add more fields if needed (refer to Open Meteo docs)
)


interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getWeatherData(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = "temperature_2m_max,temperature_2m_min,weather_code,precipitation_probability_mean",
        @Query("timezone") timezone: String = "auto",
        @Query("past_days") pastDays: Int = 2,
        @Query("forecast_days") forecastDays: Int = 4
    ): WeatherApiResponse
}


object RetrofitInstance {
    private const val BASE_URL = "https://api.open-meteo.com/"

    val weatherApi: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }
}