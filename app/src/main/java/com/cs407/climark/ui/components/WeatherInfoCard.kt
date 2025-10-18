package com.cs407.climark.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cs407.climark.data.DayWeather
import com.cs407.climark.data.WeatherIcon
import java.time.format.DateTimeFormatter

@Composable
fun WeatherInfoCard(
    days: List<DayWeather>,
    locationLabel: String,   // e.g., "43.073, -89.401"
    loading: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            // exact location label
            Text(
                text = locationLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )

            Spacer(Modifier.height(10.dp))

            if (loading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) { CircularProgressIndicator() }
            } else {
                // show day chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    days.forEach { day -> DayChip(day) }
                }
            }
        }
    }
}

@Composable
private fun DayChip(day: DayWeather) {
    val bg = if (day.isToday)
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) // highlight today
    else
        MaterialTheme.colorScheme.surfaceVariant

    val df = DateTimeFormatter.ofPattern("EEE\nMMM d") // e.g., "Fri\nOct 17"

    Column(
        modifier = Modifier
            .width(92.dp)
            .background(bg, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = day.date.format(df),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Normal
        )
        Spacer(Modifier.height(6.dp))
        Text(text = emojiFor(day.icon), style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text(text = "Precip ${day.precipChancePct ?: 0}%", style = MaterialTheme.typography.labelSmall)
        Text(text = "H ${fmt(day.tMaxC)}°  L ${fmt(day.tMinC)}°", style = MaterialTheme.typography.labelSmall)
    }
}

private fun emojiFor(icon: WeatherIcon): String = when (icon) {
    WeatherIcon.SUNNY -> "☀️"
    WeatherIcon.PARTLY_CLOUDY -> "⛅"
    WeatherIcon.CLOUDY -> "☁️"
    WeatherIcon.DRIZZLE -> "🌦️"
    WeatherIcon.RAIN -> "🌧️"
    WeatherIcon.SNOW -> "❄️"
    WeatherIcon.THUNDERSTORM -> "⛈️"
    WeatherIcon.FOG -> "🌫️"
}

private fun fmt(x: Double?): String = if (x == null) "-" else String.format("%.0f", x)