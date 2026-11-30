package com.oiltracker.app.data.seed

import kotlinx.serialization.Serializable

@Serializable
data class SeedFile(
    val car: SeedCar,
    val records: List<SeedRecord>
)

@Serializable
data class SeedCar(
    val name: String = "Patrol",
    val currentMileage: Int = 0,
    val intervalKm: Int = 5_000,
    val reminderMonths: Int = 3
)

@Serializable
data class SeedRecord(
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
