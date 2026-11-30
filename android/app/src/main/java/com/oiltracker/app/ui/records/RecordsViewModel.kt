package com.oiltracker.app.ui.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.domain.model.OilRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecordsUiState(
    val isLoading: Boolean = true,
    val records: List<OilRecord> = emptyList(),
    val query: String = "",
    val selectedBrand: String? = null,
    val brands: List<String> = emptyList(),
    val groupedByYear: Map<Int, List<OilRecord>> = emptyMap(),
    /** Totals of every oil record, independent of the active search/filter. */
    val totalCost: Double = 0.0,
    val averageCost: Double = 0.0,
    val totalRecords: Int = 0
)

class RecordsViewModel(
    private val repository: OilRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val selectedBrand = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RecordsUiState> = combine(
        repository.records,
        query,
        selectedBrand
    ) { records, currentQuery, brand ->
        val brands = records
            .map { it.brandOrFallback }
            .distinct()
            .sorted()

        val filtered = records
            .filter { record ->
                val matchesQuery = currentQuery.isBlank() || listOf(
                    record.oilType,
                    record.brandOrFallback,
                    record.serviceLocation,
                    record.notes,
                    record.changeDate.toString(),
                    record.mileage.toString()
                ).any { it.contains(currentQuery, ignoreCase = true) }

                val matchesBrand = brand == null || record.brandOrFallback == brand
                matchesQuery && matchesBrand
            }
            .sortedWith(
                compareByDescending<OilRecord> { it.changeDate }.thenByDescending { it.mileage }
            )

        RecordsUiState(
            isLoading = false,
            records = filtered,
            query = currentQuery,
            selectedBrand = brand,
            brands = brands,
            groupedByYear = filtered.groupBy { it.changeDate.year },
            totalCost = records.sumOf { it.cost },
            averageCost = if (records.isEmpty()) 0.0 else records.sumOf { it.cost } / records.size,
            totalRecords = records.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecordsUiState()
    )

    fun setQuery(value: String) {
        query.value = value
    }

    fun setBrand(value: String?) {
        selectedBrand.value = value
    }

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }
}
