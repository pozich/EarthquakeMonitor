package com.poz.earthquakemonitor.data.repository

import com.poz.earthquakemonitor.data.local.CachedEarthquakeDao
import com.poz.earthquakemonitor.data.local.SavedEarthquakeDao
import com.poz.earthquakemonitor.data.local.SavedEarthquakeEntity
import com.poz.earthquakemonitor.data.local.toCachedEntity
import com.poz.earthquakemonitor.data.local.toDomain
import com.poz.earthquakemonitor.data.local.toSavedEntity
import com.poz.earthquakemonitor.data.model.DateRange
import com.poz.earthquakemonitor.data.model.Earthquake
import com.poz.earthquakemonitor.data.remote.UsgsApiService
import com.poz.earthquakemonitor.data.remote.dto.FeatureDto
import com.poz.earthquakemonitor.data.settings.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class EarthquakeRepository(
    private val api: UsgsApiService,
    private val savedDao: SavedEarthquakeDao,
    private val cachedDao: CachedEarthquakeDao,
    private val settings: SettingsRepository,
) {

    // ---------- Кэш последней загрузки (Room) ----------

    val cachedEarthquakes: Flow<List<Earthquake>> =
        cachedDao.observeAll().map { list -> list.map { it.toDomain() } }

    /** Загружает события из USGS и полностью заменяет локальный кэш. */
    suspend fun refresh(minMagnitude: Double, range: DateRange): Int = withContext(Dispatchers.IO) {
        val start = Instant.now().minus(range.days.toLong(), ChronoUnit.DAYS)
        val response = api.queryEarthquakes(
            startTime = ISO.format(start),
            minMagnitude = minMagnitude,
        )
        val items = response.features.mapNotNull { it.toDomainOrNull() }
        cachedDao.replaceAll(items.map { it.toCachedEntity() })
        settings.setLastSync(System.currentTimeMillis())
        items.size
    }

    /** Ищет событие сначала в кэше, затем в избранном. */
    suspend fun findById(id: String): Earthquake? =
        cachedDao.getById(id)?.toDomain() ?: savedDao.getById(id)?.toDomain()

    // ---------- Избранные события: CRUD (Room) ----------

    fun observeSaved(query: String = ""): Flow<List<SavedEarthquakeEntity>> =
        if (query.isBlank()) savedDao.observeAll() else savedDao.search(query.trim())

    fun observeSavedById(id: String): Flow<SavedEarthquakeEntity?> = savedDao.observeById(id)

    suspend fun save(earthquake: Earthquake, note: String = "") {
        savedDao.insert(earthquake.toSavedEntity(note))
    }

    suspend fun restore(entity: SavedEarthquakeEntity) {
        savedDao.insert(entity)
    }

    suspend fun updateNote(id: String, note: String) {
        savedDao.updateNote(id, note)
    }

    suspend fun update(entity: SavedEarthquakeEntity) {
        savedDao.update(entity)
    }

    suspend fun deleteSaved(id: String) {
        savedDao.deleteById(id)
    }

    private companion object {
        val ISO: DateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss").withZone(ZoneOffset.UTC)
    }
}

private fun FeatureDto.toDomainOrNull(): Earthquake? {
    val coords = geometry?.coordinates ?: return null
    if (coords.size < 2) return null
    val p = properties
    return Earthquake(
        id = id,
        magnitude = p.mag,
        magType = p.magType,
        place = p.place ?: "Неизвестное место",
        timeMillis = p.time ?: return null,
        updatedMillis = p.updated,
        longitude = coords[0],
        latitude = coords[1],
        depthKm = coords.getOrElse(2) { 0.0 },
        url = p.url,
        title = p.title ?: (p.place ?: id),
        tsunami = p.tsunami == 1,
        felt = p.felt,
        significance = p.sig,
        alert = p.alert,
    )
}
