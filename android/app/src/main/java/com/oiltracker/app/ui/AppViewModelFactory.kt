package com.oiltracker.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.oiltracker.app.AppContainer
import com.oiltracker.app.ui.dashboard.DashboardViewModel
import com.oiltracker.app.ui.records.RecordsViewModel
import com.oiltracker.app.ui.repairs.RepairsViewModel
import com.oiltracker.app.ui.settings.SettingsViewModel
import com.oiltracker.app.ui.stats.StatsViewModel

class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
            DashboardViewModel(container.repository) as T

        modelClass.isAssignableFrom(RecordsViewModel::class.java) ->
            RecordsViewModel(container.repository) as T

        modelClass.isAssignableFrom(RepairsViewModel::class.java) ->
            RepairsViewModel(container.repository) as T

        modelClass.isAssignableFrom(StatsViewModel::class.java) ->
            StatsViewModel(container.repository) as T

        modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
            SettingsViewModel(container.repository, container.backupManager) as T

        else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
