package com.cs407.climark.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Icons we’ll render as emojis for now
enum class WeatherIcon { SUNNY, PARTLY_CLOUDY, CLOUDY, DRIZZLE, RAIN, SNOW, THUNDERSTORM, FOG }

// One tidy row per day for the card
data class DayWeather(
    val date: LocalDate,
    val icon: WeatherIcon,
    val precipChancePct: Int?,  // 0..100
    val tMaxC: Double?,         // °C
    val tMinC: Double?,         // °C
    val isToday: Boolean
)

// Open-Meteo WMO code → simple icon bucket
fun mapWeatherCodeToIcon(code: Int): WeatherIcon = when (code) {
    0 -> WeatherIcon.SUNNY
    1, 2 -> WeatherIcon.PARTLY_CLOUDY
    3 -> WeatherIcon.CLOUDY
    45, 48 -> WeatherIcon.FOG
    51, 53, 55 -> WeatherIcon.DRIZZLE
    61, 63, 65, 80, 81, 82 -> WeatherIcon.RAIN
    71, 73, 75, 85, 86 -> WeatherIcon.SNOW
    95, 96, 99 -> WeatherIcon.THUNDERSTORM
    else -> WeatherIcon.CLOUDY
}

private val iso = DateTimeFormatter.ISO_LOCAL_DATE

// Convert your Retrofit response into List<DayWeather> for the card
fun mapToDayWeather(resp: WeatherApiResponse): List<DayWeather> {
    val today = LocalDate.now()
    val out = ArrayList<DayWeather>(resp.daily.time.size)
    for (i in resp.daily.time.indices) {
        val date = LocalDate.parse(resp.daily.time[i], iso)
        out += DayWeather(
            date = date,
            icon = mapWeatherCodeToIcon(resp.daily.weatherCode[i]),
            precipChancePct = resp.daily.precipitationChance.getOrNull(i),
            tMaxC = resp.daily.temperature_2m_max.getOrNull(i),
            tMinC = resp.daily.temperature_2m_min.getOrNull(i),
            isToday = (date == today)
        )
    }
    return out
}