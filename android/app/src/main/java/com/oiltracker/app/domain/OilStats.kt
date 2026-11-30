package com.oiltracker.app.domain

import java.time.LocalDate

data class CountItem(
    val label: String,
    val count: Int
)

data class CostPoint(
    val date: LocalDate,
    val amount: Double
)

data class IntervalPoint(
    val date: LocalDate,
    val km: Int
)

data class OilStats(
    val totalChanges: Int = 0,
    val totalCost: Double = 0.0,
    val averageCost: Double = 0.0,
    val totalDistanceKm: Int = 0,
    val averageIntervalKm: Int = 0,
    val averageIntervalDays: Int = 0,
    val costPerKm: Double = 0.0,
    val lastIntervalKm: Int? = null,
    val brandCounts: List<CountItem> = emptyList(),
    val locationCounts: List<CountItem> = emptyList(),
    val costPoints: List<CostPoint> = emptyList(),
    val intervalPoints: List<IntervalPoint> = emptyList(),
    val changesThisYear: Int = 0,
    val costThisYear: Double = 0.0,
    val highestCost: Double = 0.0,
    val lowestCost: Double = 0.0
)
