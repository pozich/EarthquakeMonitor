package com.poz.earthquakemonitor

import android.app.Application
import com.poz.earthquakemonitor.work.RefreshWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class EarthquakeApp : Application() {

    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // Включаем/выключаем фоновую задачу по настройке из DataStore.
        appScope.launch {
            container.settingsRepository.settings
                .map { it.autoRefresh }
                .distinctUntilChanged()
                .collect { enabled ->
                    if (enabled) RefreshWorker.schedule(this@EarthquakeApp)
                    else RefreshWorker.cancel(this@EarthquakeApp)
                }
        }
    }
}
