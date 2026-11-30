package com.oiltracker.app.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.domain.OilStats
import com.oiltracker.app.domain.RepairStats
import com.oiltracker.app.domain.RepairStatsCalculator
import com.oiltracker.app.domain.StatsCalculator
import com.oiltracker.app.domain.model.OilRecord
import com.oiltracker.app.domain.model.RepairRecord
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val isLoading: Boolean = true,
    val stats: OilStats = OilStats(),
    val records: List<OilRecord> = emptyList(),
    val repairStats: RepairStats = RepairStats(),
    val repairs: List<RepairRecord> = emptyList()
)

class StatsViewModel(
    repository: OilRepository
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        repository.records,
        repository.repairs
    ) { records, repairs ->
        StatsUiState(
            isLoading = false,
            stats = StatsCalculator.calculate(records),
            records = records,
            repairStats = RepairStatsCalculator.calculate(repairs),
            repairs = repairs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )
}
