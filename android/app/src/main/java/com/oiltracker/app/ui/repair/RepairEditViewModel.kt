package com.oiltracker.app.ui.repair

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.oiltracker.app.data.repository.OilRepository
import com.oiltracker.app.domain.model.RepairRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

enum class RepairEditError {
    TYPE_REQUIRED,
    COST_REQUIRED,
    FUTURE_DATE,
    MILEAGE_INVALID,
    SAVE_FAILED
}

val RepairTypeOptions = listOf(
    "فرامل",
    "إطارات",
    "بطارية",
    "تكييف",
    "كهرباء",
    "ميكانيكا",
    "تعليق ومقصات",
    "رديتر وتبريد",
    "سمكرة ودهان",
    "صيانة دورية",
    "أخرى"
)

data class RepairEditUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val date: LocalDate = LocalDate.now(),
    val repairType: String = "",
    val partsCost: String = "",
    val laborCost: String = "",
    val location: String = "",
    val mileage: String = "",
    val notes: String = "",
    val typeSuggestions: List<String> = RepairTypeOptions,
    val error: RepairEditError? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false
) {
    val totalCost: Double
        get() = (partsCost.toDoubleOrNull() ?: 0.0) + (laborCost.toDoubleOrNull() ?: 0.0)
}

class RepairEditViewModel(
    private val repository: OilRepository,
    private val repairId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(RepairEditUiState())
    val uiState: StateFlow<RepairEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val existing = repairId?.let { repository.getRepair(it) }
            val usedTypes = repository.getAllRepairsOnce()
                .map { it.repairType }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()

            _uiState.value = RepairEditUiState(
                isLoading = false,
                isEditing = existing != null,
                date = existing?.repairDate ?: LocalDate.now(),
                repairType = existing?.repairType.orEmpty(),
                partsCost = existing?.partsCost?.let(::formatAmount).orEmpty(),
                laborCost = existing?.laborCost?.let(::formatAmount).orEmpty(),
                location = existing?.location.orEmpty(),
                mileage = existing?.mileage?.toString().orEmpty(),
                notes = existing?.notes.orEmpty(),
                typeSuggestions = (usedTypes + RepairTypeOptions).distinct()
            )
        }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(date = date, error = null) }
    }

    fun onRepairTypeChange(value: String) {
        _uiState.update { it.copy(repairType = value, error = null) }
    }

    fun onPartsCostChange(value: String) {
        val filtered = filterAmount(value) ?: return
        _uiState.update { it.copy(partsCost = filtered, error = null) }
    }

    fun onLaborCostChange(value: String) {
        val filtered = filterAmount(value) ?: return
        _uiState.update { it.copy(laborCost = filtered, error = null) }
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(location = value, error = null) }
    }

    fun onMileageChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(7)
        _uiState.update { it.copy(mileage = digits, error = null) }
    }

    fun onNotesChange(value: String) {
        _uiState.update { it.copy(notes = value, error = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun save() {
        val current = _uiState.value
        if (current.isSaving) return

        val parts = current.partsCost.toDoubleOrNull() ?: 0.0
        val labor = current.laborCost.toDoubleOrNull() ?: 0.0
        val mileage = current.mileage.takeIf { it.isNotBlank() }?.toIntOrNull()

        val error = when {
            current.repairType.isBlank() -> RepairEditError.TYPE_REQUIRED
            current.totalCost <= 0.0 -> RepairEditError.COST_REQUIRED
            current.date.isAfter(LocalDate.now()) -> RepairEditError.FUTURE_DATE
            current.mileage.isNotBlank() && (mileage == null || mileage <= 0) ->
                RepairEditError.MILEAGE_INVALID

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
                val existing = repairId?.let { repository.getRepair(it) }
                val now = Instant.now()
                repository.saveRepair(
                    RepairRecord(
                        id = existing?.id ?: repairId ?: UUID.randomUUID().toString(),
                        carName = existing?.carName ?: settings.carName,
                        repairType = current.repairType.trim(),
                        partsCost = parts.coerceAtLeast(0.0),
                        laborCost = labor.coerceAtLeast(0.0),
                        repairDate = current.date,
                        mileage = mileage,
                        location = current.location.trim(),
                        notes = current.notes.trim(),
                        createdAt = existing?.createdAt ?: now,
                        updatedAt = now
                    )
                )
            }.onSuccess {
                _uiState.update { it.copy(isSaving = false, saved = true) }
            }.onFailure {
                _uiState.update { it.copy(isSaving = false, error = RepairEditError.SAVE_FAILED) }
            }
        }
    }

    private fun filterAmount(value: String): String? {
        val filtered = value.filter { it.isDigit() || it == '.' }
        return if (filtered.count { it == '.' } <= 1) filtered else null
    }

    private fun formatAmount(value: Double): String =
        if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

    companion object {
        fun factory(
            repository: OilRepository,
            repairId: String?
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { RepairEditViewModel(repository, repairId) }
        }
    }
}
