package com.oiltracker.app

import com.oiltracker.app.domain.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StatsCalculatorTest {

    private val today = LocalDate.of(2026, 10, 22)

    @Test
    fun seedDataProducesExpectedStats() {
        val stats = StatsCalculator.calculate(seedRecords, today)

        assertEquals(8, stats.totalChanges)
        assertEquals(1_062.0, stats.totalCost, 0.001)
        assertEquals(132.75, stats.averageCost, 0.001)
        assertEquals(31_117, stats.totalDistanceKm)
        assertEquals(4_445, stats.averageIntervalKm)
        assertEquals(115, stats.averageIntervalDays)
        assertEquals(0.03413, stats.costPerKm, 0.0001)
        assertEquals(4_187, stats.lastIntervalKm)
        assertEquals(2, stats.changesThisYear)
        assertEquals(343.0, stats.costThisYear, 0.001)
        assertEquals(189.0, stats.highestCost, 0.001)
        assertEquals(85.0, stats.lowestCost, 0.001)
        assertEquals(
            listOf("كاسترول" to 3, "إيفرست" to 2),
            stats.brandCounts.take(2).map { it.label to it.count }
        )
    }

    @Test
    fun emptyRecordsProduceEmptyStats() {
        val stats = StatsCalculator.calculate(emptyList(), today)

        assertEquals(0, stats.totalChanges)
        assertEquals(0.0, stats.totalCost, 0.001)
        assertEquals(0, stats.totalDistanceKm)
        assertEquals(0, stats.averageIntervalKm)
        assertEquals(0.0, stats.costPerKm, 0.001)
    }
}
