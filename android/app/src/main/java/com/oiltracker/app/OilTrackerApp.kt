package com.oiltracker.app

import android.app.Application
import android.util.Log
import kotlinx.coroutines.launch

class OilTrackerApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.applicationScope.launch {
            runCatching { container.repository.ensureSeeded() }
                .onFailure { Log.e("OilTrackerApp", "Failed to seed initial data", it) }
        }
    }
}
