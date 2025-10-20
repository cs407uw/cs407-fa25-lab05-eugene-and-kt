package com.cs407.climark.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.google.android.gms.maps.model.LatLng
import java.util.Locale

private val DayFmt = DateTimeFormatter.ofPattern("EEE, MMM d")
private val DowFmt = DateTimeFormatter.ofPattern("EEE")

@Composable
fun WeatherInfoCard(
    days: List<DailyWeather>,
    coords: LatLng? = null,
    modifier: Modifier = Modifier
) {
    if (days.isEmpty()) return

    val today = LocalDate.now()
    val location = days.first().locationName
    val coordsText = coords?.let {
        " %.2f, %.2f".format(Locale.US, it.latitude, it.longitude)
    } ?: ""

    Card(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = "Location: $location$coordsText",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(days) { d ->
                    DayChip(
                        label = d.date.format(DowFmt),
                        max = d.maxTempC, min = d.minTempC,
                        precip = d.precipChancePct,
                        isToday = d.date == LocalDate.now(),
                        condition = d.condition
                    )
                }
            }
        }
    }
}



@Composable
private fun DayChip(
    label: String, max: Double, min: Double, precip: Int,
    isToday: Boolean, condition: WeatherCondition
) {
    val shape = RoundedCornerShape(16.dp)
    val bg = if (isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    else MaterialTheme.colorScheme.surface
    val fg = MaterialTheme.colorScheme.onSurface
    val sub = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .width(64.dp)
            .clip(shape)
            .background(bg)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label.uppercase(), fontSize = 11.sp, color = sub, textAlign = TextAlign.Center)
        Spacer(Modifier.height(2.dp))


        Icon(
            painter = painterResource(id = iconFor(condition)),
            contentDescription = null,
            modifier = Modifier.size(25.dp),
            tint = Color.Unspecified
        )

        Spacer(Modifier.height(2.dp))
        Text(
            "$precip%",
            fontSize = 11.sp,
            color = sub,
            textAlign = TextAlign.Center,
            maxLines = 1)
        Text(
            "${max.toInt()}°",
            fontSize = 15.sp,
            color = fg,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1)
        Text(
            "${min.toInt()}°",
            fontSize = 11.sp,
            color = fg,
            textAlign = TextAlign.Center,
            maxLines = 1)
    }
}