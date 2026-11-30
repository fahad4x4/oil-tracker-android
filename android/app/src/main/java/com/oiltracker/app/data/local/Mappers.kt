package com.oiltracker.app.data.local

import com.oiltracker.app.data.backup.BackupRecord
import com.oiltracker.app.data.backup.BackupRepair
import com.oiltracker.app.data.seed.SeedRecord
import com.oiltracker.app.domain.model.OilRecord
import com.oiltracker.app.domain.model.RepairRecord
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

fun OilRecordEntity.toDomain(): OilRecord = OilRecord(
    id = id,
    carName = carName,
    mileage = mileage,
    oilType = oilType,
    oilBrand = oilBrand,
    changeDate = parseDate(changeDate),
    nextChangeDate = nextChangeDate?.let(::parseDateOrNull),
    cost = cost,
    serviceLocation = serviceLocation,
    notes = notes,
    distanceFromLast = distanceFromLast,
    filterChanged = filterChanged,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt)
)

fun OilRecord.toEntity(): OilRecordEntity = OilRecordEntity(
    id = id,
    carName = carName,
    mileage = mileage,
    oilType = oilType,
    oilBrand = oilBrand,
    changeDate = changeDate.toString(),
    nextChangeDate = nextChangeDate?.toString(),
    cost = cost,
    serviceLocation = serviceLocation,
    notes = notes,
    distanceFromLast = distanceFromLast,
    filterChanged = filterChanged,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli()
)

fun SeedRecord.toEntity(now: Long): OilRecordEntity = OilRecordEntity(
    id = id.ifBlank { UUID.randomUUID().toString() },
    carName = carName.ifBlank { "Patrol" },
    mileage = mileage.coerceAtLeast(0),
    oilType = oilType.trim(),
    oilBrand = oilBrand.trim(),
    changeDate = parseDate(changeDate).toString(),
    nextChangeDate = nextChangeDate?.let(::parseDateOrNull)?.toString(),
    cost = cost.coerceAtLeast(0.0),
    serviceLocation = serviceLocation.trim(),
    notes = notes.trim(),
    distanceFromLast = distanceFromLast.coerceAtLeast(0),
    filterChanged = filterChanged || inferFilterChanged(oilType, notes),
    createdAt = now,
    updatedAt = now
)

fun BackupRecord.toEntity(now: Long): OilRecordEntity = OilRecordEntity(
    id = id.ifBlank { UUID.randomUUID().toString() },
    carName = carName.ifBlank { "Patrol" },
    mileage = mileage.coerceAtLeast(0),
    oilType = oilType.trim(),
    oilBrand = oilBrand.trim(),
    changeDate = parseDate(changeDate).toString(),
    nextChangeDate = nextChangeDate?.let(::parseDateOrNull)?.toString(),
    cost = cost.coerceAtLeast(0.0),
    serviceLocation = serviceLocation.trim(),
    notes = notes.trim(),
    distanceFromLast = distanceFromLast.coerceAtLeast(0),
    filterChanged = filterChanged || inferFilterChanged(oilType, notes),
    createdAt = now,
    updatedAt = now
)

fun OilRecord.toBackupRecord(): BackupRecord = BackupRecord(
    id = id,
    carName = carName,
    mileage = mileage,
    oilType = oilType,
    oilBrand = oilBrand,
    changeDate = changeDate.toString(),
    nextChangeDate = nextChangeDate?.toString(),
    cost = cost,
    serviceLocation = serviceLocation,
    notes = notes,
    distanceFromLast = distanceFromLast,
    filterChanged = filterChanged
)

fun RepairRecordEntity.toDomain(): RepairRecord = RepairRecord(
    id = id,
    carName = carName,
    repairType = repairType,
    partsCost = partsCost,
    laborCost = laborCost,
    repairDate = parseDate(repairDate),
    mileage = mileage?.takeIf { it > 0 },
    location = location,
    notes = notes,
    createdAt = Instant.ofEpochMilli(createdAt),
    updatedAt = Instant.ofEpochMilli(updatedAt)
)

fun RepairRecord.toEntity(): RepairRecordEntity = RepairRecordEntity(
    id = id,
    carName = carName,
    repairType = repairType,
    partsCost = partsCost.coerceAtLeast(0.0),
    laborCost = laborCost.coerceAtLeast(0.0),
    repairDate = repairDate.toString(),
    mileage = mileage?.takeIf { it > 0 },
    location = location,
    notes = notes,
    createdAt = createdAt.toEpochMilli(),
    updatedAt = updatedAt.toEpochMilli()
)

fun RepairRecord.toBackupRepair(): BackupRepair = BackupRepair(
    id = id,
    carName = carName,
    repairType = repairType,
    partsCost = partsCost,
    laborCost = laborCost,
    repairDate = repairDate.toString(),
    mileage = mileage,
    location = location,
    notes = notes
)

fun BackupRepair.toEntity(now: Long): RepairRecordEntity = RepairRecordEntity(
    id = id.ifBlank { UUID.randomUUID().toString() },
    carName = carName.ifBlank { "Patrol" },
    repairType = repairType.trim(),
    partsCost = partsCost.coerceAtLeast(0.0),
    laborCost = laborCost.coerceAtLeast(0.0),
    repairDate = parseDate(repairDate).toString(),
    mileage = mileage?.takeIf { it > 0 },
    location = location.trim(),
    notes = notes.trim(),
    createdAt = now,
    updatedAt = now
)

private fun parseDate(value: String): LocalDate =
    parseDateOrNull(value) ?: LocalDate.of(1970, 1, 1)

private fun parseDateOrNull(value: String): LocalDate? =
    runCatching { LocalDate.parse(value.trim()) }.getOrNull()

private fun inferFilterChanged(oilType: String, notes: String): Boolean {
    val text = "$oilType $notes"
    if (notes.contains("بدون فلتر")) return false
    return text.contains("فلتر") || text.contains("فلاتر") || notes.contains("مع فلتر")
}
