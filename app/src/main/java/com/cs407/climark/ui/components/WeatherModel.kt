package com.cs407.climark.ui.components

import java.time.LocalDate
import com.cs407.climark.data.DailyData

data class DailyWeather(
    val date: LocalDate,
    val maxTempC: Double,
    val minTempC: Double,
    val precipChancePct: Int,
    val condition: WeatherCondition,
    val locationName: String = ""   // optional; fill later if you reverse-geocode
)

fun DailyData.toDailyWeatherList(locationName: String = ""): List<DailyWeather> {
    val n = time.size
    return (0 until n).map { i ->
        DailyWeather(
            date = LocalDate.parse(time[i]),
            maxTempC = temperature_2m_max[i],
            minTempC = temperature_2m_min[i],
            precipChancePct = precipitation_probability_mean[i],
            condition = mapWeatherCodeToCondition(weathercode[i]),
            locationName = locationName
        )
    }
}