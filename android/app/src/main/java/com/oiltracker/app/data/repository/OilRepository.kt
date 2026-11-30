package com.oiltracker.app.data.repository

import com.oiltracker.app.data.backup.BackupCar
import com.oiltracker.app.data.backup.BackupEnvelope
import com.oiltracker.app.data.local.OilRecordDao
import com.oiltracker.app.data.local.OilRecordEntity
import com.oiltracker.app.data.local.RepairRecordDao
import com.oiltracker.app.data.local.RepairRecordEntity
import com.oiltracker.app.data.local.toBackupRecord
import com.oiltracker.app.data.local.toBackupRepair
import com.oiltracker.app.data.local.toDomain
import com.oiltracker.app.data.local.toEntity
import com.oiltracker.app.data.prefs.AppSettings
import com.oiltracker.app.data.prefs.SettingsRepository
import com.oiltracker.app.data.prefs.ThemeMode
import com.oiltracker.app.data.seed.SeedLoader
import com.oiltracker.app.domain.model.OilRecord
import com.oiltracker.app.domain.model.RepairRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate

class OilRepository(
    private val dao: OilRecordDao,
    private val repairDao: RepairRecordDao,
    private val settingsRepository: SettingsRepository,
    private val seedLoader: SeedLoader,
    private val transactionRunner: suspend (suspend () -> Unit) -> Unit = { block -> block() }
) {

    val records: Flow<List<OilRecord>> = dao.observeAll()
        .map { entities -> entities.map(OilRecordEntity::toDomain) }

    val repairs: Flow<List<RepairRecord>> = repairDao.observeAll()
        .map { entities -> entities.map(RepairRecordEntity::toDomain) }

    val settings: Flow<AppSettings> = settingsRepository.settings

    suspend fun ensureSeeded() {
        val current = settingsRepository.settings.first()
        if (current.seedCompleted) return

        if (dao.count() == 0) {
            val seed = runCatching { seedLoader.load() }.getOrNull()
            if (seed != null) {
                val now = System.currentTimeMillis()
                dao.upsertAll(seed.records.map { it.toEntity(now) })
                settingsRepository.applyCar(
                    name = seed.car.name,
                    currentMileage = seed.car.currentMileage,
                    intervalKm = seed.car.intervalKm,
                    reminderMonths = seed.car.reminderMonths
                )
                recalculateDistances()
            }
        }

        settingsRepository.setSeedCompleted(true)
    }

    suspend fun getRecord(id: String): OilRecord? = dao.getById(id)?.toDomain()

    suspend fun getAllOnce(): List<OilRecord> = dao.getAllOnce().map { it.toDomain() }

    suspend fun previousRecordFor(
        date: LocalDate,
        mileage: Int,
        excludeId: String? = null
    ): OilRecord? = getAllOnce()
        .asSequence()
        .filter { it.id != excludeId }
        .filter {
            it.changeDate < date || (it.changeDate == date && it.mileage < mileage)
        }
        .maxWithOrNull(compareBy<OilRecord> { it.changeDate }.thenBy { it.mileage })

    suspend fun save(record: OilRecord) {
        val currentSettings = settingsRepository.settings.first()
        val previous = previousRecordFor(record.changeDate, record.mileage, record.id)
        val distance = previous?.let { (record.mileage - it.mileage).coerceAtLeast(0) } ?: 0

        val entity = record.copy(
            distanceFromLast = distance,
            nextChangeDate = record.changeDate.plusMonths(
                currentSettings.reminderMonths.coerceAtLeast(1).toLong()
            ),
            updatedAt = Instant.now()
        ).toEntity()

        dao.upsert(entity)
        recalculateDistances()

        if (record.mileage > currentSettings.currentMileage) {
            settingsRepository.setCurrentMileage(record.mileage)
        }
        if (record.carName.isNotBlank() && record.carName != currentSettings.carName) {
            settingsRepository.setCarName(record.carName)
        }
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
        recalculateDistances()
    }

    suspend fun getRepair(id: String): RepairRecord? = repairDao.getById(id)?.toDomain()

    suspend fun getAllRepairsOnce(): List<RepairRecord> =
        repairDao.getAllOnce().map { it.toDomain() }

    suspend fun saveRepair(record: RepairRecord) {
        val currentSettings = settingsRepository.settings.first()
        repairDao.upsert(record.copy(updatedAt = Instant.now()).toEntity())

        val mileage = record.mileage
        if (mileage != null && mileage > currentSettings.currentMileage) {
            settingsRepository.setCurrentMileage(mileage)
        }
    }

    suspend fun deleteRepair(id: String) = repairDao.deleteById(id)

    suspend fun clearAll() {
        transactionRunner {
            dao.clear()
            repairDao.clear()
        }
    }

    suspend fun buildBackup(): BackupEnvelope {
        val current = settingsRepository.settings.first()
        return BackupEnvelope(
            exportedAt = Instant.now().toString(),
            car = BackupCar(
                name = current.carName,
                currentMileage = current.currentMileage,
                intervalKm = current.intervalKm,
                reminderMonths = current.reminderMonths
            ),
            records = getAllOnce().map { it.toBackupRecord() },
            repairs = getAllRepairsOnce().map { it.toBackupRepair() }
        )
    }

    suspend fun replaceAll(backup: BackupEnvelope) {
        val now = System.currentTimeMillis()
        val entities = backup.records.map { it.toEntity(now) }
        val repairEntities = backup.repairs?.map { it.toEntity(now) }

        // Replacing oil records and repairs must be all-or-nothing, so a bad
        // backup can never leave the user with one table wiped.
        transactionRunner {
            dao.clear()
            dao.upsertAll(entities)
            recalculateDistances()

            // A backup without a repairs section predates the feature: keep what we have.
            if (repairEntities != null) {
                repairDao.clear()
                repairDao.upsertAll(repairEntities)
            }
        }

        val maxMileage = entities.maxOfOrNull { it.mileage } ?: 0
        settingsRepository.applyCar(
            name = backup.car.name,
            currentMileage = maxOf(backup.car.currentMileage, maxMileage),
            intervalKm = backup.car.intervalKm,
            reminderMonths = backup.car.reminderMonths
        )
    }

    suspend fun updateOwnerName(name: String) = settingsRepository.setOwnerName(name)

    suspend fun updateCarName(name: String) = settingsRepository.setCarName(name)

    suspend fun updateCurrentMileage(mileage: Int) = settingsRepository.setCurrentMileage(mileage)

    suspend fun updateIntervalKm(km: Int) = settingsRepository.setIntervalKm(km)

    suspend fun updateReminderMonths(months: Int) = settingsRepository.setReminderMonths(months)

    suspend fun updateThemeMode(mode: ThemeMode) = settingsRepository.setThemeMode(mode)

    private suspend fun recalculateDistances() {
        val all = dao.getAllOnce().sortedWith(
            compareBy<OilRecordEntity> { it.changeDate }.thenBy { it.mileage }
        )

        var previous: OilRecordEntity? = null
        val changed = mutableListOf<OilRecordEntity>()

        for (entity in all) {
            val distance = previous?.let { (entity.mileage - it.mileage).coerceAtLeast(0) } ?: 0
            if (entity.distanceFromLast != distance) {
                changed += entity.copy(distanceFromLast = distance)
            }
            previous = entity
        }

        if (changed.isNotEmpty()) {
            dao.upsertAll(changed)
        }
    }
}
