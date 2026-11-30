package com.oiltracker.app.data.backup

import android.content.Context
import android.net.Uri
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

class BackupManager(
    private val context: Context
) {

    private val writer = Json {
        prettyPrint = true
        encodeDefaults = true
    }

    private val reader = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun export(uri: Uri, backup: BackupEnvelope): Result<Unit> = runCatching {
        val text = writer.encodeToString(BackupEnvelope.serializer(), backup)
        context.contentResolver.openOutputStream(uri)?.use { output ->
            output.write(text.toByteArray(Charsets.UTF_8))
        } ?: error("Cannot open destination")
    }

    fun import(uri: Uri, fallbackCar: BackupCar): Result<BackupEnvelope> = runCatching {
        val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Cannot open source")
        parse(text, fallbackCar)
    }

    fun parse(text: String, fallbackCar: BackupCar): BackupEnvelope {
        val trimmed = text.trim()
        require(trimmed.isNotEmpty()) { "Empty backup" }

        return when (val element = reader.parseToJsonElement(trimmed)) {
            is JsonArray -> {
                val records = reader.decodeFromJsonElement(
                    kotlinx.serialization.builtins.ListSerializer(BackupRecord.serializer()),
                    element
                )
                normalize(
                    BackupEnvelope(
                        exportedAt = Instant.now().toString(),
                        car = fallbackCar,
                        records = records
                    ),
                    fallbackCar
                )
            }

            is JsonObject -> {
                if (element.containsKey("car")) {
                    normalize(
                        reader.decodeFromJsonElement(BackupEnvelope.serializer(), element),
                        fallbackCar
                    )
                } else {
                    val legacy = reader.decodeFromJsonElement(LegacyEnvelope.serializer(), element)
                    require(legacy.records.isNotEmpty()) { "No records found" }
                    normalize(
                        BackupEnvelope(
                            exportedAt = legacy.exportDate ?: Instant.now().toString(),
                            car = fallbackCar,
                            records = legacy.records
                        ),
                        fallbackCar
                    )
                }
            }

            else -> error("Unsupported backup format")
        }
    }

    private fun normalize(envelope: BackupEnvelope, fallbackCar: BackupCar): BackupEnvelope {
        require(envelope.records.isNotEmpty()) { "No records found" }

        val usedIds = mutableSetOf<String>()
        val records = envelope.records.map { record ->
            val parsedDate = runCatching { LocalDate.parse(record.changeDate.trim()) }
                .getOrElse { throw IllegalArgumentException("Invalid date: ${record.changeDate}") }
            require(record.mileage >= 0) { "Invalid mileage" }
            require(record.oilType.isNotBlank()) { "Missing oil type" }

            var id = record.id.trim().ifBlank { UUID.randomUUID().toString() }
            if (!usedIds.add(id)) {
                id = UUID.randomUUID().toString()
                usedIds.add(id)
            }

            record.copy(
                id = id,
                carName = record.carName.trim().ifBlank { fallbackCar.name },
                mileage = record.mileage,
                oilType = record.oilType.trim(),
                oilBrand = record.oilBrand.trim(),
                changeDate = parsedDate.toString(),
                nextChangeDate = record.nextChangeDate
                    ?.let { runCatching { LocalDate.parse(it.trim()).toString() }.getOrNull() },
                cost = record.cost.coerceAtLeast(0.0),
                serviceLocation = record.serviceLocation.trim(),
                notes = record.notes.trim(),
                distanceFromLast = record.distanceFromLast.coerceAtLeast(0)
            )
        }.sortedWith(
            compareBy({ LocalDate.parse(it.changeDate) }, { it.mileage })
        )

        val maxMileage = records.maxOf { it.mileage }
        val car = envelope.car.copy(
            name = envelope.car.name.ifBlank { fallbackCar.name },
            currentMileage = maxOf(envelope.car.currentMileage, maxMileage),
            intervalKm = envelope.car.intervalKm.takeIf { it > 0 } ?: fallbackCar.intervalKm,
            reminderMonths = envelope.car.reminderMonths
                .takeIf { it in 1..24 } ?: fallbackCar.reminderMonths
        )

        return envelope.copy(
            exportedAt = envelope.exportedAt.ifBlank { Instant.now().toString() },
            car = car,
            records = records,
            repairs = envelope.repairs?.let { normalizeRepairs(it, fallbackCar) }
        )
    }

    private fun normalizeRepairs(
        repairs: List<BackupRepair>,
        fallbackCar: BackupCar
    ): List<BackupRepair> {
        val usedIds = mutableSetOf<String>()
        return repairs.mapNotNull { repair ->
            val parsedDate = runCatching { LocalDate.parse(repair.repairDate.trim()) }
                .getOrNull() ?: return@mapNotNull null
            val type = repair.repairType.trim()
            if (type.isBlank()) return@mapNotNull null

            var id = repair.id.trim().ifBlank { UUID.randomUUID().toString() }
            if (!usedIds.add(id)) {
                id = UUID.randomUUID().toString()
                usedIds.add(id)
            }

            repair.copy(
                id = id,
                carName = repair.carName.trim().ifBlank { fallbackCar.name },
                repairType = type,
                partsCost = repair.partsCost.coerceAtLeast(0.0),
                laborCost = repair.laborCost.coerceAtLeast(0.0),
                repairDate = parsedDate.toString(),
                mileage = repair.mileage?.takeIf { it > 0 },
                location = repair.location.trim(),
                notes = repair.notes.trim()
            )
        }.sortedWith(compareBy({ LocalDate.parse(it.repairDate) }, { it.id }))
    }
}
