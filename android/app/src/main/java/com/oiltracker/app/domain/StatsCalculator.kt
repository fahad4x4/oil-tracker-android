package com.oiltracker.app.domain

import com.oiltracker.app.domain.model.OilRecord
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

object StatsCalculator {

    fun calculate(
        records: List<OilRecord>,
        today: LocalDate = LocalDate.now()
    ): OilStats {
        if (records.isEmpty()) return OilStats()

        val sorted = records.sortedWith(
            compareBy<OilRecord> { it.changeDate }.thenBy { it.mileage }
        )

        val totalCost = sorted.sumOf { it.cost }
        val distances = sorted.zipWithNext { previous, current ->
            (current.mileage - previous.mileage).coerceAtLeast(0)
        }.filter { it > 0 }

        val dayGaps = sorted.zipWithNext { previous, current ->
            ChronoUnit.DAYS.between(previous.changeDate, current.changeDate).toInt()
        }.filter { it > 0 }

        val totalDistance = distances.sum()
        val averageIntervalKm = if (distances.isEmpty()) 0 else (totalDistance.toDouble() / distances.size).roundToInt()
        val averageIntervalDays = if (dayGaps.isEmpty()) 0 else (dayGaps.average()).roundToInt()
        val costPerKm = if (totalDistance > 0) totalCost / totalDistance else 0.0

        val brandCounts = sorted
            .groupingBy { it.oilBrand.ifBlank { "غير محدد" } }
            .eachCount()
            .map { CountItem(it.key, it.value) }
            .sortedWith(compareByDescending<CountItem> { it.count }.thenBy { it.label })

        val locationCounts = sorted
            .filter { it.serviceLocation.isNotBlank() }
            .groupingBy { it.serviceLocation.trim() }
            .eachCount()
            .map { CountItem(it.key, it.value) }
            .sortedWith(compareByDescending<CountItem> { it.count }.thenBy { it.label })

        val thisYear = sorted.filter { it.changeDate.year == today.year }

        return OilStats(
            totalChanges = sorted.size,
            totalCost = totalCost,
            averageCost = totalCost / sorted.size,
            totalDistanceKm = totalDistance,
            averageIntervalKm = averageIntervalKm,
            averageIntervalDays = averageIntervalDays,
            costPerKm = costPerKm,
            lastIntervalKm = distances.lastOrNull(),
            brandCounts = brandCounts,
            locationCounts = locationCounts,
            costPoints = sorted.map { CostPoint(it.changeDate, it.cost) },
            intervalPoints = sorted.zipWithNext { previous, current ->
                Pair(previous, current)
            }.mapNotNull { (previous, current) ->
                val km = current.mileage - previous.mileage
                if (km > 0) IntervalPoint(current.changeDate, km) else null
            },
            changesThisYear = thisYear.size,
            costThisYear = thisYear.sumOf { it.cost },
            highestCost = sorted.maxOf { it.cost },
            lowestCost = sorted.minOf { it.cost }
        )
    }
}
