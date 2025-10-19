package com.cs407.climark.ui.components

import androidx.annotation.DrawableRes
import com.cs407.climark.R

@DrawableRes
fun iconFor(condition: WeatherCondition): Int = when (condition) {
    WeatherCondition.SUNNY -> R.drawable.sun
    WeatherCondition.DRIZZLE -> R.drawable.drizzle
    WeatherCondition.FOGGY -> R.drawable.fog
    WeatherCondition.PARTLY_CLOUDY -> R.drawable.partlycloudy
    WeatherCondition.RAINY -> R.drawable.rain
    WeatherCondition.SNOWY -> R.drawable.snow
    WeatherCondition.THUNDERSTORM -> R.drawable.thunder
}