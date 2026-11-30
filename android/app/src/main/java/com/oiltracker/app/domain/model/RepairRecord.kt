package com.oiltracker.app.domain.model

import java.time.Instant
import java.time.LocalDate

data class RepairRecord(
    val id: String,
    val carName: String,
    val repairType: String,
    val partsCost: Double,
    val laborCost: Double,
    val repairDate: LocalDate,
    val mileage: Int?,
    val location: String,
    val notes: String,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    val totalCost: Double
        get() = partsCost + laborCost
}
