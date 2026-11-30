package com.oiltracker.app.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class AppSettings(
    val ownerName: String = "فهد",
    val carName: String = "Patrol",
    val currentMileage: Int = 0,
    val intervalKm: Int = 5_000,
    val reminderMonths: Int = 3,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val seedCompleted: Boolean = false
)

class SettingsRepository(
    private val dataStore: DataStore<androidx.datastore.preferences.core.Preferences>
) {

    private object Keys {
        val ownerName = stringPreferencesKey("owner_name")
        val carName = stringPreferencesKey("car_name")
        val currentMileage = intPreferencesKey("current_mileage")
        val intervalKm = intPreferencesKey("interval_km")
        val reminderMonths = intPreferencesKey("reminder_months")
        val themeMode = stringPreferencesKey("theme_mode")
        val seedCompleted = booleanPreferencesKey("seed_completed")
    }

    val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            AppSettings(
                ownerName = prefs[Keys.ownerName]?.takeIf { it.isNotBlank() } ?: "فهد",
                carName = prefs[Keys.carName]?.takeIf { it.isNotBlank() } ?: "Patrol",
                currentMileage = (prefs[Keys.currentMileage] ?: 0).coerceAtLeast(0),
                intervalKm = (prefs[Keys.intervalKm] ?: 5_000).coerceAtLeast(500),
                reminderMonths = (prefs[Keys.reminderMonths] ?: 3).coerceIn(1, 24),
                themeMode = prefs[Keys.themeMode]
                    ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: ThemeMode.SYSTEM,
                seedCompleted = prefs[Keys.seedCompleted] ?: false
            )
        }

    suspend fun setOwnerName(name: String) {
        dataStore.edit { it[Keys.ownerName] = name.trim().ifBlank { "فهد" } }
    }

    suspend fun setCarName(name: String) {
        dataStore.edit { it[Keys.carName] = name.trim().ifBlank { "Patrol" } }
    }

    suspend fun setCurrentMileage(mileage: Int) {
        dataStore.edit { it[Keys.currentMileage] = mileage.coerceAtLeast(0) }
    }

    suspend fun setIntervalKm(km: Int) {
        dataStore.edit { it[Keys.intervalKm] = km.coerceAtLeast(500) }
    }

    suspend fun setReminderMonths(months: Int) {
        dataStore.edit { it[Keys.reminderMonths] = months.coerceIn(1, 24) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.themeMode] = mode.name }
    }

    suspend fun setSeedCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.seedCompleted] = completed }
    }

    suspend fun applyCar(
        name: String,
        currentMileage: Int,
        intervalKm: Int,
        reminderMonths: Int
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.carName] = name.trim().ifBlank { "Patrol" }
            prefs[Keys.currentMileage] = currentMileage.coerceAtLeast(0)
            prefs[Keys.intervalKm] = intervalKm.coerceAtLeast(500)
            prefs[Keys.reminderMonths] = reminderMonths.coerceIn(1, 24)
            prefs[Keys.seedCompleted] = true
        }
    }
}
