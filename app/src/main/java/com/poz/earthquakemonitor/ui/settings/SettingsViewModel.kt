package com.poz.earthquakemonitor.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.poz.earthquakemonitor.data.model.DateRange
import com.poz.earthquakemonitor.data.model.DistanceUnit
import com.poz.earthquakemonitor.data.settings.AppSettings
import com.poz.earthquakemonitor.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: SettingsRepository) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setMinMagnitude(value: Float) = viewModelScope.launch { repository.setMinMagnitude(value) }
    fun setDateRange(value: DateRange) = viewModelScope.launch { repository.setDateRange(value) }
    fun setDistanceUnit(value: DistanceUnit) = viewModelScope.launch { repository.setDistanceUnit(value) }
    fun setAutoRefresh(value: Boolean) = viewModelScope.launch { repository.setAutoRefresh(value) }
}
