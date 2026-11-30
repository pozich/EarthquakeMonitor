package com.poz.earthquakemonitor.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.poz.earthquakemonitor.AppContainer
import com.poz.earthquakemonitor.EarthquakeApp
import com.poz.earthquakemonitor.ui.theme.magnitudeColor
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val DATE_TIME: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault())

fun formatDateTime(millis: Long): String = DATE_TIME.format(Instant.ofEpochMilli(millis))

fun formatRelative(millis: Long, now: Long = System.currentTimeMillis()): String {
    val minutes = (now - millis) / 60_000
    return when {
        minutes < 1 -> "только что"
        minutes < 60 -> "$minutes мин назад"
        minutes < 60 * 24 -> "${minutes / 60} ч назад"
        else -> "${minutes / (60 * 24)} дн назад"
    }
}

fun formatMagnitude(mag: Double?): String = mag?.let { "%.1f".format(it) } ?: "—"

fun formatCoordinates(lat: Double, lon: Double): String {
    val ns = if (lat >= 0) "N" else "S"
    val ew = if (lon >= 0) "E" else "W"
    return "%.3f° %s, %.3f° %s".format(kotlin.math.abs(lat), ns, kotlin.math.abs(lon), ew)
}

@Composable
fun MagnitudeBadge(magnitude: Double?, size: Dp = 48.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .background(magnitudeColor(magnitude), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = formatMagnitude(magnitude),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

/** Фабрика ViewModel, которой нужен только AppContainer. */
inline fun <reified VM : ViewModel> containerFactory(
    crossinline create: (AppContainer) -> VM,
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val app = checkNotNull(extras[APPLICATION_KEY]) as EarthquakeApp
        return create(app.container) as T
    }
}
