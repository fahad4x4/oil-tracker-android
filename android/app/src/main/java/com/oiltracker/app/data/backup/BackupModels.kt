package com.oiltracker.app.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class BackupEnvelope(
    val schemaVersion: Int = 3,
    val exportedAt: String = "",
    val car: BackupCar = BackupCar(),
    val records: List<BackupRecord> = emptyList(),
    /**
     * Null means the file predates repair support; such an import must leave
     * the existing repair log untouched instead of wiping it.
     */
    val repairs: List<BackupRepair>? = null
)

@Serializable
data class BackupCar(
    val name: String = "Patrol",
    val currentMileage: Int = 0,
    val intervalKm: Int = 5_000,
    val reminderMonths: Int = 3
)

@Serializable
data class BackupRecord(
    val id: String = "",
    val carName: String = "Patrol",
    val mileage: Int = 0,
    val oilType: String = "",
    val oilBrand: String = "",
    val changeDate: String = "",
    val nextChangeDate: String? = null,
    val cost: Double = 0.0,
    val serviceLocation: String = "",
    val notes: String = "",
    val distanceFromLast: Int = 0,
    val filterChanged: Boolean = false
)

@Serializable
data class BackupRepair(
    val id: String = "",
    val carName: String = "Patrol",
    val repairType: String = "",
    val partsCost: Double = 0.0,
    val laborCost: Double = 0.0,
    val repairDate: String = "",
    val mileage: Int? = null,
    val location: String = "",
    val notes: String = ""
)

@Serializable
internal data class LegacyEnvelope(
    val exportDate: String? = null,
    val totalRecords: Int? = null,
    val records: List<BackupRecord> = emptyList()
)
