package com.cs407.climark.ui.components

import java.time.LocalDate
import com.cs407.climark.data.DailyData

data class DailyWeather(
    val date: LocalDate,
    val maxTempC: Double,
    val minTempC: Double,
    val precipChancePct: Int,
    val condition: WeatherCondition,
    val locationName: String = ""
)

fun DailyData.toDailyWeatherList(locationName: String = ""): List<DailyWeather> {
    val n = listOf(
        time.size,
        temperature_2m_max.size,
        temperature_2m_min.size,
        weather_code.size,
        precipitation_probability_mean.size
    ).minOrNull() ?: 0
    println("Precipitation list: $precipitation_probability_mean")

    return (0 until n).map { i ->
        DailyWeather(
            date = LocalDate.parse(time[i]),
            maxTempC = temperature_2m_max[i],
            minTempC = temperature_2m_min[i],
            precipChancePct = precipitation_probability_mean.getOrNull(i)?.toInt() ?: 0,
            condition = mapWeatherCodeToCondition(weather_code[i]),
            locationName = locationName
        )
    }
}