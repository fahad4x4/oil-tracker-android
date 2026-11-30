package com.oiltracker.app

import android.content.Context
import androidx.room.withTransaction
import com.oiltracker.app.data.backup.BackupManager
import com.oiltracker.app.data.local.OilDatabase
import com.oiltracker.app.data.prefs.SettingsRepository
import com.oiltracker.app.data.prefs.settingsDataStore
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.data.seed.SeedLoader
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val database by lazy { OilDatabase.get(appContext) }

    private val settingsRepository by lazy {
        SettingsRepository(appContext.settingsDataStore)
    }

    private val seedLoader by lazy { SeedLoader(appContext) }

    val repository: OilRepository by lazy {
        OilRepository(
            dao = database.oilRecordDao(),
            repairDao = database.repairRecordDao(),
            settingsRepository = settingsRepository,
            seedLoader = seedLoader,
            transactionRunner = { block -> database.withTransaction { block() } }
        )
    }

    val backupManager: BackupManager by lazy { BackupManager(appContext) }
}
