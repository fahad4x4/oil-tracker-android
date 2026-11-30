package com.oiltracker.app.domain

data class RepairStats(
    val totalRepairs: Int = 0,
    val totalParts: Double = 0.0,
    val totalLabor: Double = 0.0,
    val totalCost: Double = 0.0,
    val averageCost: Double = 0.0,
    val highestCost: Double = 0.0,
    val lowestCost: Double = 0.0,
    val repairsThisYear: Int = 0,
    val costThisYear: Double = 0.0,
    val typeCounts: List<CountItem> = emptyList(),
    val locationCounts: List<CountItem> = emptyList(),
    val costPoints: List<CostPoint> = emptyList()
)
