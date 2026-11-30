package com.oiltracker.app.ui.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.domain.model.OilRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class EditError {
    REQUIRED,
    MILEAGE_NOT_GREATER,
    FUTURE_DATE,
    SAVE_FAILED
}

data class EditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val date: LocalDate = LocalDate.now(),
    val mileage: String = "",
    val oilType: String = "",
    val oilBrand: String = "",
    val cost: String = "",
    val serviceLocation: String = "",
    val notes: String = "",
    val filterChanged: Boolean = false,
    val previousMileage: Int? = null,
    val previousDate: LocalDate? = null,
    val distanceFromLast: Int? = null,
    val brands: List<String> = BrandOptions,
    val oilSuggestions: List<String> = emptyList(),
    val error: EditError? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

val BrandOptions = listOf(
    "كاسترول",
    "إيفرست",
    "بترومين",
    "توتال",
    "فالفولين",
    "موبيل",
    "موتول",
    "أخرى",
    "غير محدد"
)

class EditRecordViewModel(
    private val repository: OilRepository,
    private val recordId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditUiState())
    val uiState: StateFlow<EditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = recordId?.let { repository.getRecord(it) }
            val all = repository.getAllOnce()
            val date = existing?.changeDate ?: LocalDate.now()
            val mileage = existing?.mileage ?: Int.MAX_VALUE
            val previous = repository.previousRecordFor(date, mileage, recordId)

            _uiState.value = EditUiState(
                isLoading = false,
                isEditing = existing != null,
                date = date,
                mileage = existing?.mileage?.toString().orEmpty(),
                oilType = existing?.oilType.orEmpty(),
                oilBrand = existing?.oilBrand.orEmpty(),
                cost = existing?.cost?.let { formatCost(it) }.orEmpty(),
                serviceLocation = existing?.serviceLocation.orEmpty(),
                notes = existing?.notes.orEmpty(),
                filterChanged = existing?.filterChanged ?: false,
                previousMileage = previous?.mileage,
                previousDate = previous?.changeDate,
                oilSuggestions = buildSuggestions(all)
            ).let(::recomputeDistance)
        }
    }

    /**
     * Recent first, de-duplicated on a normalised key so "إيفرست 20w50 SL" and
     * "إيفرست 20w50 SL + فلاتر" collapse into one chip. The filter flag already
     * records whether a filter was changed, so it does not belong in the label.
     */
    private fun buildSuggestions(records: List<OilRecord>): List<String> = records
        .sortedByDescending { it.changeDate }
        .map { it.oilType.trim() }
        .filter { it.isNotBlank() }
        .distinctBy(::suggestionKey)
        .take(10)

    private fun suggestionKey(value: String): String = value
        .lowercase()
        .replace("فلاتر", "فلتر")
        .replace("+", " ")
        .filterNot { it == '(' || it == ')' }
        .replace(Regex("\\s+"), " ")
        .removeSuffix("فلتر")
        .trim()

    fun onDateSelected(date: LocalDate) {
        viewModelScope.launch {
            val current = _uiState.value
            val mileage = current.mileage.toIntOrNull() ?: Int.MAX_VALUE
            val previous = repository.previousRecordFor(date, mileage, recordId)
            _uiState.value = recomputeDistance(
                current.copy(
                    date = date,
                    previousMileage = previous?.mileage,
                    previousDate = previous?.changeDate,
                    error = null
                )
            )
        }
    }

    fun onMileageChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(7)
        _uiState.update { recomputeDistance(it.copy(mileage = digits, error = null)) }
    }

    fun onOilTypeChange(value: String) {
        _uiState.update { it.copy(oilType = value, error = null) }
    }

    fun onBrandChange(value: String) {
        _uiState.update { it.copy(oilBrand = value, error = null) }
    }

    fun onCostChange(value: String) {
        val filtered = value.filter { it.isDigit() || it == '.' }
        if (filtered.count { it == '.' } <= 1) {
            _uiState.update { it.copy(cost = filtered, error = null) }
        }
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(serviceLocation = value, error = null) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.copy(notes = value, error = null) }
    }

    fun onFilterChanged(value: Boolean) {
        _uiState.update { it.copy(filterChanged = value, error = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun save() {
        val current = _uiState.value
        if (current.isSaving) return

        val mileage = current.mileage.toIntOrNull()
        val cost = current.cost.toDoubleOrNull() ?: 0.0
        val error = when {
            current.oilType.isBlank() || mileage == null || mileage <= 0 -> EditError.REQUIRED
            current.date.isAfter(LocalDate.now()) -> EditError.FUTURE_DATE
            current.previousMileage != null && mileage <= current.previousMileage ->
                EditError.MILEAGE_NOT_GREATER

            else -> null
        }

        if (error != null) {
            _uiState.update { it.copy(error = error) }
            return
        }

        _uiState.update { it.copy(isSaving = true, error = null) }

        viewModelScope.launch {
            runCatching {
                val settings = repository.settings.first()
                val existing = recordId?.let { repository.getRecord(it) }
                val now = Instant.now()
                val record = OilRecord(
                    id = existing?.id ?: recordId ?: UUID.randomUUID().toString(),
                    carName = existing?.carName ?: settings.carName,
                    mileage = requireNotNull(mileage),
                    oilType = current.oilType.trim(),
                    oilBrand = current.oilBrand.trim(),
                    changeDate = current.date,
                    nextChangeDate = current.date.plusMonths(
                        settings.reminderMonths.coerceAtLeast(1).toLong()
                    ),
                    cost = cost.coerceAtLeast(0.0),
                    serviceLocation = current.serviceLocation.trim(),
                    notes = current.notes.trim(),
                    distanceFromLast = current.distanceFromLast ?: 0,
                    filterChanged = current.filterChanged,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
                repository.save(record)
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, saved = true) }
            }.onFailure {
                _uiState.update { it.copy(isSaving = false, error = EditError.SAVE_FAILED) }
            }
        }
    }

    private fun recomputeDistance(state: EditUiState): EditUiState {
        val mileage = state.mileage.toIntOrNull()
        val previous = state.previousMileage
        val distance = if (mileage != null && previous != null && mileage > previous) {
            mileage - previous
        } else {
            null
        }
        return state.copy(distanceFromLast = distance)
    }

    private fun formatCost(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

    companion object {
        fun factory(
            repository: OilRepository,
            recordId: String?
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { EditRecordViewModel(repository, recordId) }
        }
    }
}
