package com.oiltracker.app

import com.oiltracker.app.domain.model.OilRecord
import com.oiltracker.app.domain.model.RepairRecord
import java.time.Instant
import java.time.LocalDate

fun testRecord(
    date: String,
    mileage: Int,
    cost: Double,
    brand: String,
    oilType: String = "20W-50"
): OilRecord = OilRecord(
    id = date,
    carName = "Patrol",
    mileage = mileage,
    oilType = oilType,
    oilBrand = brand,
    changeDate = LocalDate.parse(date),
    nextChangeDate = null,
    cost = cost,
    serviceLocation = "",
    notes = "",
    distanceFromLast = 0,
    filterChanged = false,
    createdAt = Instant.EPOCH,
    updatedAt = Instant.EPOCH
)

val seedRecords = listOf(
    testRecord("2024-08-07", 102812, 110.0, "إيفرست", "إيفرست 20w50 SL + فلاتر"),
    testRecord("2024-09-09", 108414, 85.0, "بترومين", "بترومين ألترا 7 20w50 SL"),
    testRecord("2024-11-06", 113908, 95.0, "إيفرست", "إيفرست 20w50 SL"),
    testRecord("2025-01-11", 119846, 120.0, "كاسترول", "كاسترول 10w40 + فلتر"),
    testRecord("2025-08-02", 121542, 120.0, "كاسترول", "10w30"),
    testRecord("2025-09-14", 123929, 189.0, "كاسترول", "10w 40"),
    testRecord("2026-07-16", 129742, 158.0, "", "20/40"),
    testRecord("2026-10-22", 133929, 185.0, "أخرى", "20W-50")
)

fun testRepair(
    date: String,
    type: String,
    parts: Double,
    labor: Double,
    location: String = "",
    mileage: Int? = null
): RepairRecord = RepairRecord(
    id = "$date-$type",
    carName = "Patrol",
    repairType = type,
    partsCost = parts,
    laborCost = labor,
    repairDate = LocalDate.parse(date),
    mileage = mileage,
    location = location,
    notes = "",
    createdAt = Instant.EPOCH,
    updatedAt = Instant.EPOCH
)
