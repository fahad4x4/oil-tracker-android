package com.oiltracker.app.domain.model

import java.time.Instant
import java.time.LocalDate

data class OilRecord(
    val id: String,
    val carName: String,
    val mileage: Int,
    val oilType: String,
    val oilBrand: String,
    val changeDate: LocalDate,
    val nextChangeDate: LocalDate?,
    val cost: Double,
    val serviceLocation: String,
    val notes: String,
    val distanceFromLast: Int,
    val filterChanged: Boolean,
    val createdAt: Instant,
    val updatedAt: Instant
) {
    val brandOrFallback: String
        get() = oilBrand.ifBlank { "غير محدد" }
}
