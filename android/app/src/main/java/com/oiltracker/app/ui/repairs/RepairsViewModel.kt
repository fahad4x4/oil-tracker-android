package com.oiltracker.app.ui.repairs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.domain.RepairStats
import com.oiltracker.app.domain.RepairStatsCalculator
import com.oiltracker.app.domain.model.RepairRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RepairsUiState(
    val isLoading: Boolean = true,
    val repairs: List<RepairRecord> = emptyList(),
    val query: String = "",
    val stats: RepairStats = RepairStats(),
    val groupedByYear: Map<Int, List<RepairRecord>> = emptyMap()
)

class RepairsViewModel(
    private val repository: OilRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<RepairsUiState> = combine(
        repository.repairs,
        query
    ) { repairs, currentQuery ->
        val filtered = repairs
            .filter { repair ->
                currentQuery.isBlank() || listOf(
                    repair.repairType,
                    repair.location,
                    repair.notes,
                    repair.repairDate.toString()
                ).any { it.contains(currentQuery, ignoreCase = true) }
            }
            .sortedWith(
                compareByDescending<RepairRecord> { it.repairDate }
                    .thenByDescending { it.createdAt }
            )

        RepairsUiState(
            isLoading = false,
            repairs = filtered,
            query = currentQuery,
            stats = RepairStatsCalculator.calculate(repairs),
            groupedByYear = filtered.groupBy { it.repairDate.year }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RepairsUiState()
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.deleteRepair(id) }
    }
}
