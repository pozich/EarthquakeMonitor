package com.poz.earthquakemonitor.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.poz.earthquakemonitor.data.model.DateRange
import com.poz.earthquakemonitor.data.model.DistanceUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

data class AppSettings(
    val minMagnitude: Float = 2.5f,
    val dateRange: DateRange = DateRange.WEEK,
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
    val autoRefresh: Boolean = true,
    val lastSyncMillis: Long = 0L,
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val MIN_MAGNITUDE = floatPreferencesKey("min_magnitude")
        val DATE_RANGE = stringPreferencesKey("date_range")
        val DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val AUTO_REFRESH = booleanPreferencesKey("auto_refresh")
        val LAST_SYNC = longPreferencesKey("last_sync")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        val defaults = AppSettings()
        AppSettings(
            minMagnitude = p[Keys.MIN_MAGNITUDE] ?: defaults.minMagnitude,
            dateRange = p[Keys.DATE_RANGE]
                ?.let { runCatching { DateRange.valueOf(it) }.getOrNull() }
                ?: defaults.dateRange,
            distanceUnit = p[Keys.DISTANCE_UNIT]
                ?.let { runCatching { DistanceUnit.valueOf(it) }.getOrNull() }
                ?: defaults.distanceUnit,
            autoRefresh = p[Keys.AUTO_REFRESH] ?: defaults.autoRefresh,
            lastSyncMillis = p[Keys.LAST_SYNC] ?: defaults.lastSyncMillis,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setMinMagnitude(value: Float) {
        context.dataStore.edit { it[Keys.MIN_MAGNITUDE] = value }
    }

    suspend fun setDateRange(value: DateRange) {
        context.dataStore.edit { it[Keys.DATE_RANGE] = value.name }
    }

    suspend fun setDistanceUnit(value: DistanceUnit) {
        context.dataStore.edit { it[Keys.DISTANCE_UNIT] = value.name }
    }

    suspend fun setAutoRefresh(value: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_REFRESH] = value }
    }

    suspend fun setLastSync(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC] = millis }
    }
}
