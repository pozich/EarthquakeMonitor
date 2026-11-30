package com.poz.earthquakemonitor.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poz.earthquakemonitor.data.model.DateRange
import com.poz.earthquakemonitor.data.model.DistanceUnit
import com.poz.earthquakemonitor.ui.common.containerFactory
import com.poz.earthquakemonitor.ui.common.formatDateTime
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    contentPadding: PaddingValues,
    viewModel: SettingsViewModel = viewModel(
        factory = containerFactory { SettingsViewModel(it.settingsRepository) }
    ),
) {
    val s by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.padding(contentPadding),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { TopAppBar(title = { Text("Настройки") }) },
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // remember(key) — слайдер подхватывает значение из DataStore, но тянется плавно.
            var mag by remember(s.minMagnitude) { mutableFloatStateOf(s.minMagnitude) }
            Section("Пороговая магнитуда: %.1f".format(mag)) {
                Text(
                    "События слабее порога не загружаются и не показываются.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = mag,
                    onValueChange = { mag = (it * 2).roundToInt() / 2f },
                    onValueChangeFinished = { viewModel.setMinMagnitude(mag) },
                    valueRange = 0f..8f,
                    steps = 15,
                )
            }
            HorizontalDivider()

            Section("Период по умолчанию") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DateRange.entries.forEach { r ->
                        FilterChip(
                            selected = s.dateRange == r,
                            onClick = { viewModel.setDateRange(r) },
                            label = { Text(r.label) },
                        )
                    }
                }
            }
            HorizontalDivider()

            Section("Единицы расстояния") {
                DistanceUnit.entries.forEach { u ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = s.distanceUnit == u,
                                onClick = { viewModel.setDistanceUnit(u) },
                                role = Role.RadioButton,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = s.distanceUnit == u, onClick = null)
                        Text(
                            when (u) {
                                DistanceUnit.KM -> "Километры"
                                DistanceUnit.MI -> "Мили"
                            },
                            Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
            HorizontalDivider()

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Фоновое обновление", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "WorkManager раз в час загружает свежие данные USGS (нужна сеть).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = s.autoRefresh, onCheckedChange = viewModel::setAutoRefresh)
            }
            Text(
                if (s.lastSyncMillis > 0) "Последняя синхронизация: ${formatDateTime(s.lastSyncMillis)}"
                else "Синхронизации ещё не было",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Источник данных: USGS Earthquake Hazards Program",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}
