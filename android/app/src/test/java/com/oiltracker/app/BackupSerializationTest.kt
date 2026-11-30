package com.oiltracker.app

import com.oiltracker.app.data.backup.BackupCar
import com.oiltracker.app.data.backup.BackupEnvelope
import com.oiltracker.app.data.backup.BackupRecord
import com.oiltracker.app.data.backup.BackupRepair
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupSerializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Test
    fun envelopeRoundTripPreservesData() {
        val envelope = BackupEnvelope(
            exportedAt = "2026-10-22T00:00:00Z",
            car = BackupCar("Patrol", 133_929, 5_000, 3),
            records = listOf(
                BackupRecord(
                    id = "64f8cfc3-0265-413d-a710-04d7c9c4d8ba",
                    carName = "Patrol",
                    mileage = 133_929,
                    oilType = "20W-50",
                    oilBrand = "أخرى",
                    changeDate = "2026-10-22",
                    cost = 185.0,
                    serviceLocation = "ثادق",
                    notes = "مع فلتر",
                    distanceFromLast = 4_187,
                    filterChanged = true
                )
            )
        )

        val text = json.encodeToString(BackupEnvelope.serializer(), envelope)
        val decoded = json.decodeFromString(BackupEnvelope.serializer(), text)

        assertEquals(envelope, decoded)
    }

    @Test
    fun legacyArrayFormatIsReadable() {
        val legacy = """
            [{"carName":"Patrol","changeDate":"2025-09-14","cost":189.0,
            "distanceFromLast":4083,"id":"x","mileage":123929,
            "nextChangeDate":"2025-12-14","notes":"بدون فلتر ٧ علب",
            "oilBrand":"كاسترول","oilType":"10w 40",
            "serviceLocation":"محطة الحارثي"}]
        """.trimIndent()

        val records = json.decodeFromString(
            ListSerializer(BackupRecord.serializer()),
            legacy
        )

        assertEquals(1, records.size)
        assertEquals(123_929, records[0].mileage)
        assertEquals("بدون فلتر ٧ علب", records[0].notes)
        assertEquals(false, records[0].filterChanged)
    }

    @Test
    fun repairsSurviveRoundTrip() {
        val envelope = BackupEnvelope(
            exportedAt = "2026-11-17T00:00:00Z",
            car = BackupCar("Patrol", 133_929, 5_000, 3),
            records = listOf(
                BackupRecord(
                    id = "r1",
                    mileage = 133_929,
                    oilType = "20W-50",
                    changeDate = "2026-10-22"
                )
            ),
            repairs = listOf(
                BackupRepair(
                    id = "p1",
                    repairType = "فرامل",
                    partsCost = 400.0,
                    laborCost = 150.0,
                    repairDate = "2026-03-10",
                    mileage = 120_500,
                    location = "ورشة النور",
                    notes = "فحمات أمامية"
                )
            )
        )

        val text = json.encodeToString(BackupEnvelope.serializer(), envelope)
        val decoded = json.decodeFromString(BackupEnvelope.serializer(), text)

        assertEquals(1, decoded.repairs?.size)
        assertEquals(550.0, decoded.repairs!![0].partsCost + decoded.repairs!![0].laborCost, 0.001)
        assertEquals("ورشة النور", decoded.repairs!![0].location)
        assertEquals(envelope, decoded)
    }

    @Test
    fun legacyBackupWithoutRepairsLeavesRepairsUnspecified() {
        val legacy = """
            {"schemaVersion":2,"exportedAt":"2026-10-22T00:00:00Z",
            "car":{"name":"Patrol","currentMileage":133929,"intervalKm":5000,"reminderMonths":3},
            "records":[{"id":"x","carName":"Patrol","mileage":133929,"oilType":"20W-50",
            "changeDate":"2026-10-22","cost":185.0}]}
        """.trimIndent()

        val decoded = json.decodeFromString(BackupEnvelope.serializer(), legacy)

        assertEquals(null, decoded.repairs)
        assertEquals(1, decoded.records.size)
    }
}
