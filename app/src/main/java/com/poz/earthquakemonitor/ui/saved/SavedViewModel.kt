package com.poz.earthquakemonitor.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poz.earthquakemonitor.data.local.SavedEarthquakeEntity
import com.poz.earthquakemonitor.data.model.DistanceUnit
import com.poz.earthquakemonitor.data.repository.EarthquakeRepository
import com.poz.earthquakemonitor.data.settings.SettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SavedUiState(
    val items: List<SavedEarthquakeEntity> = emptyList(),
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
)

@OptIn(ExperimentalCoroutinesApi::class)
class SavedViewModel(
    private val repository: EarthquakeRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    val uiState: StateFlow<SavedUiState> = combine(
        _query.flatMapLatest { repository.observeSaved(it) },
        settingsRepository.settings,
    ) { items, settings ->
        SavedUiState(items, settings.distanceUnit)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedUiState())

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun updateNote(entity: SavedEarthquakeEntity, note: String) {
        viewModelScope.launch { repository.update(entity.copy(note = note.trim())) }
    }

    fun delete(entity: SavedEarthquakeEntity) {
        viewModelScope.launch { repository.deleteSaved(entity.id) }
    }

    fun restore(entity: SavedEarthquakeEntity) {
        viewModelScope.launch { repository.restore(entity) }
    }
}
