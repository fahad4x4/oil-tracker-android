package com.oiltracker.app.domain.model

import java.time.LocalDate

enum class ReminderLevel {
    GOOD,
    SOON,
    OVERDUE,
    UNKNOWN
}

data class Reminder(
    val lastRecord: OilRecord?,
    val nextMileage: Int?,
    val remainingKm: Int?,
    val nextDate: LocalDate?,
    val daysRemaining: Long?,
    val kmLevel: ReminderLevel,
    val dateLevel: ReminderLevel
) {
    val overallLevel: ReminderLevel
        get() = when {
            kmLevel == ReminderLevel.OVERDUE || dateLevel == ReminderLevel.OVERDUE -> ReminderLevel.OVERDUE
            kmLevel == ReminderLevel.SOON || dateLevel == ReminderLevel.SOON -> ReminderLevel.SOON
            kmLevel == ReminderLevel.UNKNOWN && dateLevel == ReminderLevel.UNKNOWN -> ReminderLevel.UNKNOWN
            else -> ReminderLevel.GOOD
        }

    val progress: Float
        get() {
            val last = lastRecord ?: return 0f
            val driven = (nextMileage?.minus(last.mileage) ?: 0) - (remainingKm ?: 0)
            val interval = (nextMileage ?: last.mileage) - last.mileage
            if (interval <= 0) return 0f
            return (driven.toFloat() / interval.toFloat()).coerceIn(0f, 1f)
        }
}
