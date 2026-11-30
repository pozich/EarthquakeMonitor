package com.poz.earthquakemonitor.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poz.earthquakemonitor.data.model.DateRange
import com.poz.earthquakemonitor.data.model.DistanceUnit
import com.poz.earthquakemonitor.data.model.Earthquake
import com.poz.earthquakemonitor.data.repository.EarthquakeRepository
import com.poz.earthquakemonitor.data.settings.AppSettings
import com.poz.earthquakemonitor.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ListUiState(
    val earthquakes: List<Earthquake> = emptyList(),
    val savedIds: Set<String> = emptySet(),
    val minMagnitude: Float = AppSettings().minMagnitude,
    val dateRange: DateRange = AppSettings().dateRange,
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
    val lastSyncMillis: Long = 0L,
    val isRefreshing: Boolean = false,
    val error: String? = null,
)

private data class Transient(val isRefreshing: Boolean = false, val error: String? = null)

class EarthquakeListViewModel(
    private val repository: EarthquakeRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val transient = MutableStateFlow(Transient())

    private val _sliderValue = MutableStateFlow<Float?>(null)
    /** Значение слайдера во время перетаскивания (до сохранения в DataStore). */
    val sliderValue: StateFlow<Float?> = _sliderValue.asStateFlow()

    val uiState: StateFlow<ListUiState> = combine(
        repository.cachedEarthquakes,
        repository.observeSaved(),
        settingsRepository.settings,
        transient,
    ) { cached, saved, settings, t ->
        val from = System.currentTimeMillis() - settings.dateRange.days * 24L * 3600 * 1000
        ListUiState(
            // Кэш мог быть загружен с другими фильтрами — дофильтровываем локально.
            earthquakes = cached.filter {
                (it.magnitude ?: 0.0) >= settings.minMagnitude && it.timeMillis >= from
            },
            savedIds = saved.mapTo(HashSet()) { it.id },
            minMagnitude = settings.minMagnitude,
            dateRange = settings.dateRange,
            distanceUnit = settings.distanceUnit,
            lastSyncMillis = settings.lastSyncMillis,
            isRefreshing = t.isRefreshing,
            error = t.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListUiState())

    init {
        viewModelScope.launch {
            val s = settingsRepository.current()
            val stale = System.currentTimeMillis() - s.lastSyncMillis > 10 * 60_000
            if (stale) refresh()
        }
    }

    fun refresh() {
        if (transient.value.isRefreshing) return
        viewModelScope.launch {
            transient.value = Transient(isRefreshing = true)
            val s = settingsRepository.settings.first()
            try {
                repository.refresh(s.minMagnitude.toDouble(), s.dateRange)
                transient.value = Transient()
            } catch (e: Exception) {
                transient.value = Transient(error = "Не удалось загрузить данные: ${e.message ?: e.javaClass.simpleName}")
            }
        }
    }

    fun onSliderChange(value: Float) {
        _sliderValue.value = value
    }

    fun onSliderFinished() {
        val value = _sliderValue.value ?: return
        viewModelScope.launch {
            settingsRepository.setMinMagnitude(value)
            _sliderValue.value = null
            refresh()
        }
    }

    fun onDateRangeSelected(range: DateRange) {
        viewModelScope.launch {
            settingsRepository.setDateRange(range)
            refresh()
        }
    }

    fun toggleSaved(earthquake: Earthquake) {
        viewModelScope.launch {
            if (earthquake.id in uiState.value.savedIds) repository.deleteSaved(earthquake.id)
            else repository.save(earthquake)
        }
    }

    fun consumeError() {
        transient.update { it.copy(error = null) }
    }
}
