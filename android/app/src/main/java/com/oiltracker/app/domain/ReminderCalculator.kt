package com.oiltracker.app.domain

import com.oiltracker.app.domain.model.CarProfile
import com.oiltracker.app.domain.model.OilRecord
import com.oiltracker.app.domain.model.Reminder
import com.oiltracker.app.domain.model.ReminderLevel
import java.time.LocalDate
import java.time.temporal.ChronoUnit

object ReminderCalculator {

    private const val SOON_KM_THRESHOLD = 1_000
    private const val SOON_DAYS_THRESHOLD = 14L

    fun calculate(
        records: List<OilRecord>,
        car: CarProfile,
        today: LocalDate = LocalDate.now()
    ): Reminder {
        val last = records.maxWithOrNull(
            compareBy<OilRecord> { it.changeDate }.thenBy { it.mileage }
        ) ?: return Reminder(
            lastRecord = null,
            nextMileage = null,
            remainingKm = null,
            nextDate = null,
            daysRemaining = null,
            kmLevel = ReminderLevel.UNKNOWN,
            dateLevel = ReminderLevel.UNKNOWN
        )

        val interval = car.intervalKm.coerceAtLeast(1)
        val currentMileage = maxOf(car.currentMileage, last.mileage)
        val driven = (currentMileage - last.mileage).coerceAtLeast(0)
        val remaining = interval - driven
        val nextMileage = last.mileage + interval
        val nextDate = last.changeDate.plusMonths(car.reminderMonths.coerceAtLeast(1).toLong())
        val days = ChronoUnit.DAYS.between(today, nextDate)

        val kmLevel = when {
            remaining <= 0 -> ReminderLevel.OVERDUE
            remaining <= SOON_KM_THRESHOLD -> ReminderLevel.SOON
            else -> ReminderLevel.GOOD
        }
        val dateLevel = when {
            days < 0 -> ReminderLevel.OVERDUE
            days <= SOON_DAYS_THRESHOLD -> ReminderLevel.SOON
            else -> ReminderLevel.GOOD
        }

        return Reminder(
            lastRecord = last,
            nextMileage = nextMileage,
            remainingKm = remaining,
            nextDate = nextDate,
            daysRemaining = days,
            kmLevel = kmLevel,
            dateLevel = dateLevel
        )
    }
}
