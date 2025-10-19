package com.cs407.climark.ui.components

enum class WeatherCondition {
    SUNNY, DRIZZLE, FOGGY, PARTLY_CLOUDY, RAINY, SNOWY, THUNDERSTORM
}


fun mapWeatherCodeToCondition(code: Int): WeatherCondition = when (code) {
    0 -> WeatherCondition.SUNNY
    1, 2 -> WeatherCondition.PARTLY_CLOUDY
    3 -> WeatherCondition.FOGGY
    in 51..57 -> WeatherCondition.DRIZZLE
    in 61..67 -> WeatherCondition.RAINY
    in 71..77 -> WeatherCondition.SNOWY
    in 80..82 -> WeatherCondition.RAINY
    in 95..99 -> WeatherCondition.THUNDERSTORM
    else -> WeatherCondition.PARTLY_CLOUDY
}