package com.poz.earthquakemonitor.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poz.earthquakemonitor.data.local.SavedEarthquakeEntity
import com.poz.earthquakemonitor.data.model.DistanceUnit
import com.poz.earthquakemonitor.data.model.Earthquake
import com.poz.earthquakemonitor.data.repository.EarthquakeRepository
import com.poz.earthquakemonitor.data.settings.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = true,
    val earthquake: Earthquake? = null,
    val saved: SavedEarthquakeEntity? = null,
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
)

class EarthquakeDetailViewModel(
    private val id: String,
    private val repository: EarthquakeRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val loaded = MutableStateFlow<Earthquake?>(null)
    private val loading = MutableStateFlow(true)

    val uiState: StateFlow<DetailUiState> = combine(
        loaded,
        loading,
        repository.observeSavedById(id),
        settingsRepository.settings,
    ) { eq, isLoading, saved, settings ->
        DetailUiState(
            isLoading = isLoading,
            earthquake = eq,
            saved = saved,
            distanceUnit = settings.distanceUnit,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())

    init {
        viewModelScope.launch {
            loaded.value = repository.findById(id)
            loading.value = false
        }
    }

    fun toggleSaved() {
        val eq = loaded.value ?: return
        viewModelScope.launch {
            if (uiState.value.saved != null) repository.deleteSaved(eq.id) else repository.save(eq)
        }
    }

    fun saveNote(note: String) {
        viewModelScope.launch { repository.updateNote(id, note.trim()) }
    }
}
