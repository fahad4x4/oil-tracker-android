package com.oiltracker.app

import com.oiltracker.app.domain.ReminderCalculator
import com.oiltracker.app.domain.model.CarProfile
import com.oiltracker.app.domain.model.ReminderLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ReminderCalculatorTest {

    private val today = LocalDate.of(2026, 10, 22)
    private val car = CarProfile(
        name = "Patrol",
        currentMileage = 133_929,
        intervalKm = 5_000,
        reminderMonths = 3
    )

    @Test
    fun freshChangeIsGood() {
        val reminder = ReminderCalculator.calculate(seedRecords, car, today)

        assertEquals(5_000, reminder.remainingKm)
        assertEquals(138_929, reminder.nextMileage)
        assertEquals(LocalDate.of(2027, 1, 22), reminder.nextDate)
        assertEquals(92L, reminder.daysRemaining)
        assertEquals(ReminderLevel.GOOD, reminder.kmLevel)
        assertEquals(ReminderLevel.GOOD, reminder.dateLevel)
        assertEquals(ReminderLevel.GOOD, reminder.overallLevel)
        assertEquals(0f, reminder.progress, 0.001f)
    }

    @Test
    fun overdueMileageIsDetected() {
        val reminder = ReminderCalculator.calculate(
            records = seedRecords,
            car = car.copy(currentMileage = 139_000),
            today = today
        )

        assertEquals(-71, reminder.remainingKm)
        assertEquals(ReminderLevel.OVERDUE, reminder.kmLevel)
        assertEquals(ReminderLevel.OVERDUE, reminder.overallLevel)
        assertEquals(1f, reminder.progress, 0.001f)
    }

    @Test
    fun soonMileageIsDetected() {
        val reminder = ReminderCalculator.calculate(
            records = seedRecords,
            car = car.copy(currentMileage = 138_000),
            today = today
        )

        assertEquals(929, reminder.remainingKm)
        assertEquals(ReminderLevel.SOON, reminder.kmLevel)
        assertEquals(ReminderLevel.SOON, reminder.overallLevel)
    }

    @Test
    fun overdueDateIsDetected() {
        val recordsUntilJuly = seedRecords.filter { it.changeDate <= LocalDate.of(2026, 7, 16) }
        val reminder = ReminderCalculator.calculate(
            records = recordsUntilJuly,
            car = car.copy(currentMileage = 129_742),
            today = today
        )

        assertEquals(LocalDate.of(2026, 10, 16), reminder.nextDate)
        assertEquals(-6L, reminder.daysRemaining)
        assertEquals(ReminderLevel.OVERDUE, reminder.dateLevel)
        assertEquals(ReminderLevel.OVERDUE, reminder.overallLevel)
    }

    @Test
    fun noRecordsReturnsUnknown() {
        val reminder = ReminderCalculator.calculate(emptyList(), car, today)

        assertNull(reminder.remainingKm)
        assertNull(reminder.nextMileage)
        assertNull(reminder.daysRemaining)
        assertEquals(ReminderLevel.UNKNOWN, reminder.overallLevel)
    }
}
