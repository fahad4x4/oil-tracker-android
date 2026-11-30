package com.oiltracker.app.domain.model

data class CarProfile(
    val name: String = "Patrol",
    val currentMileage: Int = 0,
    val intervalKm: Int = 5_000,
    val reminderMonths: Int = 3
)
