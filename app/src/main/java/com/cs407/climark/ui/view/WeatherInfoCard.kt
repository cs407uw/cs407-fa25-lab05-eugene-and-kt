package com.cs407.climark.ui.view

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cs407.climark.data.DayWeather
import com.cs407.climark.data.WeatherIcon
import com.cs407.climark.R
import java.time.format.DateTimeFormatter


@Composable
fun WeatherInfoCard(
    days: List<DayWeather>,
    locationLabel: String,     // e.g., "43.073, -89.401"
    loading: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = locationLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
            )
            Spacer(Modifier.height(10.dp))

            if (loading) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            } else {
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
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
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

        // If you haven’t added drawables yet, see the note below.
        Image(
            painter = painterResource(iconResFor(day.icon)),
            contentDescription = "Weather icon",
            modifier = Modifier.size(32.dp)
        )

        Spacer(Modifier.height(6.dp))
        Text(text = "Precip ${day.precipChancePct ?: 0}%", style = MaterialTheme.typography.labelSmall)
        Text(
            text = "H ${fmt(day.tMaxC)}°  L ${fmt(day.tMinC)}°",
            style = MaterialTheme.typography.labelSmall
        )
    }
}

private fun fmt(x: Double?): String = if (x == null) "-" else String.format("%.0f", x)

private fun iconResFor(icon: WeatherIcon): Int = when (icon) {
    WeatherIcon.SUNNY -> R.drawable.sun
    WeatherIcon.PARTLY_CLOUDY -> R.drawable.partlycloudy
    WeatherIcon.DRIZZLE -> R.drawable.hail
    WeatherIcon.RAIN -> R.drawable.rain
    WeatherIcon.SNOW -> R.drawable.snow
    WeatherIcon.THUNDERSTORM -> R.drawable.thunder
    WeatherIcon.FOG -> R.drawable.fog
}