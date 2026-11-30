package com.oiltracker.app.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oiltracker.app.data.backup.BackupCar
import com.oiltracker.app.data.backup.BackupEnvelope
import com.oiltracker.app.data.backup.BackupManager
import com.oiltracker.app.data.prefs.AppSettings
import com.oiltracker.app.data.prefs.ThemeMode
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.domain.StatsCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface SettingsMessage {
    data object Saved : SettingsMessage
    data object ExportSuccess : SettingsMessage
    data object ExportError : SettingsMessage
    data object ImportError : SettingsMessage
    data class ImportSuccess(val count: Int) : SettingsMessage
    data object Cleared : SettingsMessage
}

data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val recordCount: Int = 0,
    val repairCount: Int = 0,
    val averageIntervalKm: Int = 0,
    val message: SettingsMessage? = null,
    val isBusy: Boolean = false,
    val pendingImport: BackupEnvelope? = null
)

class SettingsViewModel(
    private val repository: OilRepository,
    private val backupManager: BackupManager
) : ViewModel() {

    private val message = MutableStateFlow<SettingsMessage?>(null)
    private val isBusy = MutableStateFlow(false)
    private val pendingImport = MutableStateFlow<BackupEnvelope?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(
            repository.settings,
            repository.records,
            repository.repairs
        ) { settings, records, repairs -> Triple(settings, records, repairs) },
        message,
        isBusy,
        pendingImport
    ) { (settings, records, repairs), currentMessage, busy, pending ->
        SettingsUiState(
            settings = settings,
            recordCount = records.size,
            repairCount = repairs.size,
            averageIntervalKm = StatsCalculator.calculate(records).averageIntervalKm,
            message = currentMessage,
            isBusy = busy,
            pendingImport = pending
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun clearMessage() {
        message.value = null
    }

    fun updateOwnerName(name: String) {
        viewModelScope.launch {
            repository.updateOwnerName(name)
            message.value = SettingsMessage.Saved
        }
    }

    fun updateCarName(name: String) {
        viewModelScope.launch {
            repository.updateCarName(name)
            message.value = SettingsMessage.Saved
        }
    }

    fun updateCurrentMileage(mileage: Int) {
        viewModelScope.launch {
            repository.updateCurrentMileage(mileage)
            message.value = SettingsMessage.Saved
        }
    }

    fun updateIntervalKm(km: Int) {
        viewModelScope.launch {
            repository.updateIntervalKm(km)
            message.value = SettingsMessage.Saved
        }
    }

    fun updateReminderMonths(months: Int) {
        viewModelScope.launch {
            repository.updateReminderMonths(months)
            message.value = SettingsMessage.Saved
        }
    }

    fun updateTheme(mode: ThemeMode) {
        viewModelScope.launch { repository.updateThemeMode(mode) }
    }

    fun export(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            try {
                val backup = repository.buildBackup()
                val result = withContext(Dispatchers.IO) {
                    backupManager.export(uri, backup)
                }
                message.value = if (result.isSuccess) {
                    SettingsMessage.ExportSuccess
                } else {
                    SettingsMessage.ExportError
                }
            } catch (_: Exception) {
                message.value = SettingsMessage.ExportError
            } finally {
                isBusy.value = false
            }
        }
    }

    fun prepareImport(uri: Uri) {
        viewModelScope.launch {
            isBusy.value = true
            try {
                val settings = repository.settings.first()
                val fallback = BackupCar(
                    name = settings.carName,
                    currentMileage = settings.currentMileage,
                    intervalKm = settings.intervalKm,
                    reminderMonths = settings.reminderMonths
                )
                val result = withContext(Dispatchers.IO) {
                    backupManager.import(uri, fallback)
                }
                result
                    .onSuccess { pendingImport.value = it }
                    .onFailure { message.value = SettingsMessage.ImportError }
            } catch (_: Exception) {
                message.value = SettingsMessage.ImportError
            } finally {
                isBusy.value = false
            }
        }
    }

    fun confirmImport() {
        val backup = pendingImport.value ?: return
        viewModelScope.launch {
            isBusy.value = true
            try {
                repository.replaceAll(backup)
                pendingImport.value = null
                message.value = SettingsMessage.ImportSuccess(backup.records.size)
            } catch (_: Exception) {
                message.value = SettingsMessage.ImportError
            } finally {
                isBusy.value = false
            }
        }
    }

    fun cancelImport() {
        pendingImport.value = null
    }

    fun clearAll() {
        viewModelScope.launch {
            isBusy.value = true
            try {
                repository.clearAll()
                message.value = SettingsMessage.Cleared
            } finally {
                isBusy.value = false
            }
        }
    }
}
