package com.poz.earthquakemonitor

import android.content.Context
import com.poz.earthquakemonitor.data.local.AppDatabase
import com.poz.earthquakemonitor.data.remote.UsgsApiService
import com.poz.earthquakemonitor.data.repository.EarthquakeRepository
import com.poz.earthquakemonitor.data.settings.SettingsRepository

// Ручной DI: единственные экземпляры зависимостей на всё приложение.
class AppContainer(context: Context) {
    private val database = AppDatabase.build(context)
    private val api = UsgsApiService.create()

    val settingsRepository = SettingsRepository(context)

    val earthquakeRepository = EarthquakeRepository(
        api = api,
        savedDao = database.savedDao(),
        cachedDao = database.cachedDao(),
        settings = settingsRepository,
    )
}
