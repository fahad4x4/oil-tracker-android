package com.oiltracker.app.domain

import com.oiltracker.app.domain.model.RepairRecord
import java.time.LocalDate

object RepairStatsCalculator {

    fun calculate(
        repairs: List<RepairRecord>,
        today: LocalDate = LocalDate.now()
    ): RepairStats {
        if (repairs.isEmpty()) return RepairStats()

        val sorted = repairs.sortedWith(
            compareBy<RepairRecord> { it.repairDate }.thenBy { it.id }
        )

        val totalParts = sorted.sumOf { it.partsCost }
        val totalLabor = sorted.sumOf { it.laborCost }
        val totalCost = totalParts + totalLabor
        val thisYear = sorted.filter { it.repairDate.year == today.year }

        val typeCounts = sorted
            .groupingBy { it.repairType.ifBlank { "غير محدد" } }
            .eachCount()
            .map { CountItem(it.key, it.value) }
            .sortedWith(compareByDescending<CountItem> { it.count }.thenBy { it.label })

        val locationCounts = sorted
            .filter { it.location.isNotBlank() }
            .groupingBy { it.location.trim() }
            .eachCount()
            .map { CountItem(it.key, it.value) }
            .sortedWith(compareByDescending<CountItem> { it.count }.thenBy { it.label })

        return RepairStats(
            totalRepairs = sorted.size,
            totalParts = totalParts,
            totalLabor = totalLabor,
            totalCost = totalCost,
            averageCost = totalCost / sorted.size,
            highestCost = sorted.maxOf { it.totalCost },
            lowestCost = sorted.minOf { it.totalCost },
            repairsThisYear = thisYear.size,
            costThisYear = thisYear.sumOf { it.totalCost },
            typeCounts = typeCounts,
            locationCounts = locationCounts,
            costPoints = sorted
                .filter { it.totalCost > 0.0 }
                .map { CostPoint(it.repairDate, it.totalCost) }
        )
    }
}
