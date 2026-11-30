package com.poz.earthquakemonitor.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poz.earthquakemonitor.data.model.DateRange
import com.poz.earthquakemonitor.data.model.DistanceUnit
import com.poz.earthquakemonitor.data.model.Earthquake
import com.poz.earthquakemonitor.ui.common.MagnitudeBadge
import com.poz.earthquakemonitor.ui.common.containerFactory
import com.poz.earthquakemonitor.ui.common.formatDateTime
import com.poz.earthquakemonitor.ui.common.formatRelative
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarthquakeListScreen(
    onOpenDetail: (String) -> Unit,
    contentPadding: PaddingValues,
    viewModel: EarthquakeListViewModel = viewModel(
        factory = containerFactory { EarthquakeListViewModel(it.earthquakeRepository, it.settingsRepository) }
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val slider by viewModel.sliderValue.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.error) {
        state.error?.let {
            snackbar.showSnackbar(it)
            viewModel.consumeError()
        }
    }

    Scaffold(
        modifier = Modifier.padding(contentPadding),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("Землетрясения") },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Обновить")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { inner ->
        Column(Modifier.padding(inner).fillMaxSize()) {
            FilterPanel(
                minMagnitude = slider ?: state.minMagnitude,
                dateRange = state.dateRange,
                onMagnitudeChange = viewModel::onSliderChange,
                onMagnitudeFinished = viewModel::onSliderFinished,
                onDateRange = viewModel::onDateRangeSelected,
            )
            Text(
                text = buildString {
                    append("Найдено: ${state.earthquakes.size}")
                    if (state.lastSyncMillis > 0) append(" · обновлено ${formatRelative(state.lastSyncMillis)}")
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (state.earthquakes.isEmpty() && !state.isRefreshing) {
                    EmptyState()
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(state.earthquakes, key = { it.id }) { eq ->
                            EarthquakeRow(
                                earthquake = eq,
                                isSaved = eq.id in state.savedIds,
                                unit = state.distanceUnit,
                                onClick = { onOpenDetail(eq.id) },
                                onToggleSaved = { viewModel.toggleSaved(eq) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPanel(
    minMagnitude: Float,
    dateRange: DateRange,
    onMagnitudeChange: (Float) -> Unit,
    onMagnitudeFinished: () -> Unit,
    onDateRange: (DateRange) -> Unit,
) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(
            "Магнитуда от %.1f".format(minMagnitude),
            style = MaterialTheme.typography.titleSmall,
        )
        Slider(
            value = minMagnitude,
            onValueChange = { onMagnitudeChange((it * 2).roundToInt() / 2f) },
            onValueChangeFinished = onMagnitudeFinished,
            valueRange = 0f..8f,
            steps = 15,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DateRange.entries.forEach { range ->
                FilterChip(
                    selected = range == dateRange,
                    onClick = { onDateRange(range) },
                    label = { Text(range.label) },
                )
            }
        }
    }
}

@Composable
fun EarthquakeRow(
    earthquake: Earthquake,
    isSaved: Boolean,
    unit: DistanceUnit,
    onClick: () -> Unit,
    onToggleSaved: () -> Unit,
    subtitle: String? = null,
    onEdit: (() -> Unit)? = null,
) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MagnitudeBadge(earthquake.magnitude)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    earthquake.place,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${formatDateTime(earthquake.timeMillis)} · глубина ${unit.format(earthquake.depthKm)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (earthquake.tsunami) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                        Text(
                            " Угроза цунами",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Изменить заметку")
                }
            }
            IconButton(onClick = onToggleSaved) {
                Icon(
                    if (isSaved) Icons.Filled.Star else Icons.Outlined.StarOutline,
                    contentDescription = if (isSaved) "Убрать из сохранённых" else "Сохранить",
                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyState() {
    // verticalScroll нужен, чтобы жест pull-to-refresh срабатывал и на пустом экране.
    Box(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "Нет событий для выбранных фильтров.\nПотяните вниз, чтобы обновить.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
