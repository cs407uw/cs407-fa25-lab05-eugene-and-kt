package com.cs407.climark.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter

// Icons we’ll render as emojis for now
enum class WeatherIcon { SUNNY, PARTLY_CLOUDY, DRIZZLE, RAIN, SNOW, THUNDERSTORM, FOG }

// One tidy row per day for the card
data class DayWeather(
    val date: LocalDate,
    val icon: WeatherIcon,
    val precipChancePct: Int?,  // 0..100
    val tMaxC: Double?,         // °C
    val tMinC: Double?,         // °C
    val isToday: Boolean
)
