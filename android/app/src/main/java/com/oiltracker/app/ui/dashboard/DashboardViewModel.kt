package com.oiltracker.app.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.domain.OilStats
import com.oiltracker.app.domain.ReminderCalculator
import com.oiltracker.app.domain.RepairStats
import com.oiltracker.app.domain.RepairStatsCalculator
import com.oiltracker.app.domain.StatsCalculator
import com.oiltracker.app.domain.model.CarProfile
import com.oiltracker.app.domain.model.OilRecord
import com.oiltracker.app.domain.model.Reminder
import com.oiltracker.app.domain.model.ReminderLevel
import com.oiltracker.app.domain.model.RepairRecord
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class DashboardUiState(
    val isLoading: Boolean = true,
    val ownerName: String = "فهد",
    val car: CarProfile = CarProfile(),
    val records: List<OilRecord> = emptyList(),
    val reminder: Reminder = Reminder(
        lastRecord = null,
        nextMileage = null,
        remainingKm = null,
        nextDate = null,
        daysRemaining = null,
        kmLevel = ReminderLevel.UNKNOWN,
        dateLevel = ReminderLevel.UNKNOWN
    ),
    val stats: OilStats = OilStats(),
    val recentRecords: List<OilRecord> = emptyList(),
    val repairs: List<RepairRecord> = emptyList(),
    val repairStats: RepairStats = RepairStats()
) {
    /** Everything spent on the car: oil changes plus repairs. */
    val totalSpent: Double
        get() = stats.totalCost + repairStats.totalCost

    val spendThisYear: Double
        get() = stats.costThisYear + repairStats.costThisYear

    val costPerKm: Double
        get() = if (stats.totalDistanceKm > 0) {
            totalSpent / stats.totalDistanceKm
        } else {
            0.0
        }

    /** Share of the total spend that went to repairs, 0f..1f. */
    val repairShare: Float
        get() {
            val total = totalSpent
            if (total <= 0.0) return 0f
            return (repairStats.totalCost / total).toFloat().coerceIn(0f, 1f)
        }
}

class DashboardViewModel(
    repository: OilRepository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.records,
        repository.settings,
        repository.repairs
    ) { records, settings, repairs ->
        val car = CarProfile(
            name = settings.carName,
            currentMileage = settings.currentMileage,
            intervalKm = settings.intervalKm,
            reminderMonths = settings.reminderMonths
        )
        val sortedRecords = records.sortedWith(
            compareByDescending<OilRecord> { it.changeDate }.thenByDescending { it.mileage }
        )
        DashboardUiState(
            isLoading = !settings.seedCompleted,
            ownerName = settings.ownerName,
            car = car,
            records = records,
            reminder = ReminderCalculator.calculate(records, car),
            stats = StatsCalculator.calculate(records),
            recentRecords = sortedRecords.take(3),
            repairs = repairs,
            repairStats = RepairStatsCalculator.calculate(repairs)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )
}
