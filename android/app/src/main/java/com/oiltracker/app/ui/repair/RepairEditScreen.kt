package com.oiltracker.app.ui.repair

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oiltracker.app.R
import com.oiltracker.app.ui.components.AppCard
import com.oiltracker.app.ui.components.AppDatePickerDialog
import com.oiltracker.app.ui.components.AppTopBar
import com.oiltracker.app.ui.components.BrandChip
import com.oiltracker.app.ui.components.DividerLine
import com.oiltracker.app.ui.components.LoadingScreen
import com.oiltracker.app.ui.components.PrimaryButton
import com.oiltracker.app.ui.theme.LocalExtendedColors
import com.oiltracker.app.ui.util.Formatters
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RepairEditScreen(
    state: RepairEditUiState,
    onBack: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onRepairTypeChange: (String) -> Unit,
    onPartsCostChange: (String) -> Unit,
    onLaborCostChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onMileageChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onSave: () -> Unit,
    onErrorDismiss: () -> Unit
) {
    if (state.isLoading) {
        LoadingScreen()
        return
    }

    val ext = LocalExtendedColors.current
    val focusManager = LocalFocusManager.current
    val haptic = LocalHapticFeedback.current
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        AppTopBar(
            title = if (state.isEditing) {
                stringResource(R.string.repair_edit_title_edit)
            } else {
                stringResource(R.string.repair_edit_title_new)
            },
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.error != null) {
                item {
                    RepairErrorBanner(error = state.error, onDismiss = onErrorDismiss)
                }
            }

            item {
                RepairSectionLabel(stringResource(R.string.repair_edit_section_details))
            }

            item {
                AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.repair_edit_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(5.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = Formatters.date(state.date),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    DividerLine()

                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.repair_edit_type),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.repairType,
                            onValueChange = onRepairTypeChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Build,
                                    contentDescription = null,
                                    tint = ext.secondaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.repair_edit_type_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.secondaryText
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = repairFieldColors()
                        )
                        if (state.typeSuggestions.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                items(state.typeSuggestions, key = { it }) { suggestion ->
                                    BrandChip(
                                        label = suggestion,
                                        selected = state.repairType == suggestion,
                                        onClick = { onRepairTypeChange(suggestion) }
                                    )
                                }
                            }
                        }
                    }

                    DividerLine()

                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.repair_edit_location),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.location,
                            onValueChange = onLocationChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = ext.secondaryText
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = repairFieldColors()
                        )
                    }
                }
            }

            item {
                RepairSectionLabel(stringResource(R.string.repair_edit_section_costs))
            }

            item {
                AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                    AmountField(
                        label = stringResource(R.string.repair_edit_parts_cost),
                        value = state.partsCost,
                        onValueChange = onPartsCostChange
                    )

                    DividerLine()

                    AmountField(
                        label = stringResource(R.string.repair_edit_labor_cost),
                        value = state.laborCost,
                        onValueChange = onLaborCostChange
                    )

                    DividerLine()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.repair_edit_total),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${Formatters.money(state.totalCost)} ريال",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                RepairSectionLabel(stringResource(R.string.edit_section_notes))
            }

            item {
                AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.repair_edit_mileage),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.mileage,
                            onValueChange = onMileageChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            suffix = { Text(stringResource(R.string.dashboard_km)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = repairFieldColors()
                        )
                    }

                    DividerLine()

                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.repair_edit_notes),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.notes,
                            onValueChange = onNotesChange,
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.repair_edit_notes_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.secondaryText
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = repairFieldColors()
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            PrimaryButton(
                text = if (state.isSaving) {
                    stringResource(R.string.repair_edit_saving)
                } else {
                    stringResource(R.string.repair_edit_save)
                },
                onClick = {
                    focusManager.clearFocus()
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSave()
                },
                loading = state.isSaving
            )
        }
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDate = state.date,
            onDateSelected = onDateSelected,
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun AmountField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    val ext = LocalExtendedColors.current
    Column(Modifier.padding(vertical = 12.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = ext.secondaryText
        )
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            suffix = { Text(stringResource(R.string.dashboard_rial)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(14.dp),
            colors = repairFieldColors()
        )
    }
}

@Composable
private fun RepairSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun repairFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = LocalExtendedColors.current.separator,
    focusedContainerColor = LocalExtendedColors.current.card,
    unfocusedContainerColor = LocalExtendedColors.current.card,
    cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
private fun RepairErrorBanner(
    error: RepairEditError,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val message = when (error) {
        RepairEditError.TYPE_REQUIRED -> stringResource(R.string.repair_edit_error_type)
        RepairEditError.COST_REQUIRED -> stringResource(R.string.repair_edit_error_cost)
        RepairEditError.FUTURE_DATE -> stringResource(R.string.repair_edit_error_date_future)
        RepairEditError.MILEAGE_INVALID -> stringResource(R.string.repair_edit_error_mileage)
        RepairEditError.SAVE_FAILED -> stringResource(R.string.common_error)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ext.danger.copy(alpha = 0.10f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = ext.danger,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ext.danger,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.common_close),
                    tint = ext.danger,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
