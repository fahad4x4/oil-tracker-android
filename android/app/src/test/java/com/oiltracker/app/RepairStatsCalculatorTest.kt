package com.oiltracker.app

import com.oiltracker.app.domain.RepairStatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RepairStatsCalculatorTest {

    private val today = LocalDate.of(2026, 11, 17)

    private val repairs = listOf(
        testRepair("2026-03-10", "فرامل", parts = 400.0, labor = 150.0, location = "ورشة النور"),
        testRepair("2026-08-15", "بطارية", parts = 350.0, labor = 0.0),
        testRepair("2025-12-01", "تكييف", parts = 200.0, labor = 300.0, location = "ورشة النور")
    )

    @Test
    fun totalsCombinePartsAndLabor() {
        val stats = RepairStatsCalculator.calculate(repairs, today)

        assertEquals(3, stats.totalRepairs)
        assertEquals(950.0, stats.totalParts, 0.001)
        assertEquals(450.0, stats.totalLabor, 0.001)
        assertEquals(1_400.0, stats.totalCost, 0.001)
        assertEquals(466.666, stats.averageCost, 0.001)
        assertEquals(550.0, stats.highestCost, 0.001)
        assertEquals(350.0, stats.lowestCost, 0.001)
    }

    @Test
    fun yearlyTotalsOnlyCountCurrentYear() {
        val stats = RepairStatsCalculator.calculate(repairs, today)

        assertEquals(2, stats.repairsThisYear)
        assertEquals(900.0, stats.costThisYear, 0.001)
    }

    @Test
    fun typeAndLocationCountsAreGrouped() {
        val stats = RepairStatsCalculator.calculate(repairs, today)

        assertEquals(3, stats.typeCounts.size)
        assertEquals(2, stats.locationCounts.single().count)
        assertEquals("ورشة النور", stats.locationCounts.single().label)
    }

    @Test
    fun emptyRepairsProduceEmptyStats() {
        val stats = RepairStatsCalculator.calculate(emptyList(), today)

        assertEquals(0, stats.totalRepairs)
        assertEquals(0.0, stats.totalCost, 0.001)
        assertEquals(0.0, stats.averageCost, 0.001)
        assertEquals(0, stats.costPoints.size)
    }

    @Test
    fun partsOnlyRepairStillCounts() {
        val stats = RepairStatsCalculator.calculate(
            listOf(testRepair("2026-05-05", "إطارات", parts = 1_200.0, labor = 0.0)),
            today
        )

        assertEquals(1_200.0, stats.totalCost, 0.001)
        assertEquals(0.0, stats.totalLabor, 0.001)
    }
}
