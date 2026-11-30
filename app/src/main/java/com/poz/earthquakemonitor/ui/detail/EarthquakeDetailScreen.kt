package com.poz.earthquakemonitor.ui.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.poz.earthquakemonitor.data.local.SavedEarthquakeEntity
import com.poz.earthquakemonitor.data.model.DistanceUnit
import com.poz.earthquakemonitor.data.model.Earthquake
import com.poz.earthquakemonitor.ui.common.containerFactory
import com.poz.earthquakemonitor.ui.common.formatCoordinates
import com.poz.earthquakemonitor.ui.common.formatDateTime
import com.poz.earthquakemonitor.ui.common.formatRelative

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EarthquakeDetailScreen(
    id: String,
    onBack: () -> Unit,
    viewModel: EarthquakeDetailViewModel = viewModel(
        key = "detail-$id",
        factory = containerFactory { EarthquakeDetailViewModel(id, it.earthquakeRepository, it.settingsRepository) },
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Подробности") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (state.earthquake != null) {
                        IconButton(onClick = viewModel::toggleSaved) {
                            val saved = state.saved != null
                            Icon(
                                if (saved) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = if (saved) "Убрать из сохранённых" else "Сохранить",
                            )
                        }
                    }
                },
            )
        },
    ) { inner ->
        val eq = state.earthquake
        when {
            state.isLoading -> Box(Modifier.padding(inner).fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }
            eq == null -> Box(Modifier.padding(inner).fillMaxSize(), Alignment.Center) {
                Text("Событие не найдено — возможно, кэш был обновлён.")
            }
            else -> DetailContent(
                earthquake = eq,
                saved = state.saved,
                unit = state.distanceUnit,
                onSaveNote = viewModel::saveNote,
                onToggleSaved = viewModel::toggleSaved,
                modifier = Modifier.padding(inner),
            )
        }
    }
}

@Composable
private fun DetailContent(
    earthquake: Earthquake,
    saved: SavedEarthquakeEntity?,
    unit: DistanceUnit,
    onSaveNote: (String) -> Unit,
    onToggleSaved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.toArgb()
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val magnitude = (earthquake.magnitude ?: 0.0).toFloat()

    Column(
        modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Interop: классический View внутри Compose.
        AndroidView(
            factory = { ctx -> MagnitudeGaugeView(ctx) },
            update = { view ->
                view.trackColor = trackColor
                view.textColor = textColor
                view.setMagnitude(magnitude)
            },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
        )

        Text(earthquake.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)

        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoRow("Время", "${formatDateTime(earthquake.timeMillis)} (${formatRelative(earthquake.timeMillis)})")
                InfoRow("Магнитуда", buildString {
                    append(earthquake.magnitude?.let { "%.2f".format(it) } ?: "нет данных")
                    earthquake.magType?.let { append(" ($it)") }
                })
                InfoRow("Место", earthquake.place)
                InfoRow("Координаты", formatCoordinates(earthquake.latitude, earthquake.longitude))
                InfoRow("Глубина", unit.format(earthquake.depthKm))
                InfoRow("Цунами", if (earthquake.tsunami) "есть предупреждение" else "нет")
                earthquake.felt?.let { InfoRow("Ощутили", "$it чел.") }
                earthquake.significance?.let { InfoRow("Значимость", "$it / 1000") }
                earthquake.alert?.let { InfoRow("Уровень PAGER", it) }
                earthquake.updatedMillis?.let { InfoRow("Обновлено", formatDateTime(it)) }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = {
                    val label = Uri.encode(earthquake.place)
                    val uri = Uri.parse("geo:${earthquake.latitude},${earthquake.longitude}?q=${earthquake.latitude},${earthquake.longitude}($label)")
                    openIntent(context, Intent(Intent.ACTION_VIEW, uri))
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.Map, contentDescription = null)
                Text(" На карте")
            }
            earthquake.url?.let { url ->
                OutlinedButton(
                    onClick = { openIntent(context, Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                    Text(" USGS")
                }
            }
        }

        HorizontalDivider()

        if (saved == null) {
            Button(onClick = onToggleSaved, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.StarOutline, contentDescription = null)
                Text(" Сохранить событие")
            }
        } else {
            NoteEditor(initial = saved.note, onSave = onSaveNote)
        }
    }
}

@Composable
private fun NoteEditor(initial: String, onSave: (String) -> Unit) {
    var text by rememberSaveable(initial) { mutableStateOf(initial) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Заметка", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Например: ощущалось в городе, 3 балла") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )
        TextButton(
            onClick = { onSave(text) },
            enabled = text.trim() != initial,
            modifier = Modifier.align(Alignment.End),
        ) { Text("Сохранить заметку") }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.4f),
        )
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.6f))
    }
}

private fun openIntent(context: android.content.Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "Нет приложения для открытия", Toast.LENGTH_SHORT).show()
    }
}
