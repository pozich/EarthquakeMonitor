package com.poz.earthquakemonitor.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.poz.earthquakemonitor.data.model.Earthquake

// Избранные события пользователя (полный CRUD + заметка).
@Entity(tableName = "saved_earthquakes")
data class SavedEarthquakeEntity(
    @PrimaryKey val id: String,
    val magnitude: Double?,
    @ColumnInfo(name = "mag_type") val magType: String?,
    val place: String,
    @ColumnInfo(name = "time_millis") val timeMillis: Long,
    val latitude: Double,
    val longitude: Double,
    @ColumnInfo(name = "depth_km") val depthKm: Double,
    val url: String?,
    val title: String,
    val tsunami: Boolean,
    val felt: Int?,
    val significance: Int?,
    val alert: String?,
    val note: String = "",
    @ColumnInfo(name = "saved_at") val savedAt: Long = System.currentTimeMillis(),
)

// Локальный кэш последней загрузки — его обновляет WorkManager, экран списка читает из него.
@Entity(tableName = "cached_earthquakes")
data class CachedEarthquakeEntity(
    @PrimaryKey val id: String,
    val magnitude: Double?,
    @ColumnInfo(name = "mag_type") val magType: String?,
    val place: String,
    @ColumnInfo(name = "time_millis") val timeMillis: Long,
    @ColumnInfo(name = "updated_millis") val updatedMillis: Long?,
    val latitude: Double,
    val longitude: Double,
    @ColumnInfo(name = "depth_km") val depthKm: Double,
    val url: String?,
    val title: String,
    val tsunami: Boolean,
    val felt: Int?,
    val significance: Int?,
    val alert: String?,
)

fun SavedEarthquakeEntity.toDomain() = Earthquake(
    id = id, magnitude = magnitude, magType = magType, place = place,
    timeMillis = timeMillis, updatedMillis = null, latitude = latitude,
    longitude = longitude, depthKm = depthKm, url = url, title = title,
    tsunami = tsunami, felt = felt, significance = significance, alert = alert,
)

fun CachedEarthquakeEntity.toDomain() = Earthquake(
    id = id, magnitude = magnitude, magType = magType, place = place,
    timeMillis = timeMillis, updatedMillis = updatedMillis, latitude = latitude,
    longitude = longitude, depthKm = depthKm, url = url, title = title,
    tsunami = tsunami, felt = felt, significance = significance, alert = alert,
)

fun Earthquake.toSavedEntity(note: String = "") = SavedEarthquakeEntity(
    id = id, magnitude = magnitude, magType = magType, place = place,
    timeMillis = timeMillis, latitude = latitude, longitude = longitude,
    depthKm = depthKm, url = url, title = title, tsunami = tsunami,
    felt = felt, significance = significance, alert = alert, note = note,
)

fun Earthquake.toCachedEntity() = CachedEarthquakeEntity(
    id = id, magnitude = magnitude, magType = magType, place = place,
    timeMillis = timeMillis, updatedMillis = updatedMillis, latitude = latitude,
    longitude = longitude, depthKm = depthKm, url = url, title = title,
    tsunami = tsunami, felt = felt, significance = significance, alert = alert,
)
