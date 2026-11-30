package com.oiltracker.app.ui.edit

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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun EditRecordScreen(
    state: EditUiState,
    onBack: () -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onMileageChange: (String) -> Unit,
    onOilTypeChange: (String) -> Unit,
    onBrandChange: (String) -> Unit,
    onCostChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onFilterChanged: (Boolean) -> Unit,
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
    var brandExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        AppTopBar(
            title = if (state.isEditing) {
                stringResource(R.string.edit_title_edit)
            } else {
                stringResource(R.string.edit_title_new)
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
                    ErrorBanner(
                        error = state.error,
                        previousMileage = state.previousMileage,
                        onDismiss = onErrorDismiss
                    )
                }
            }

            item {
                SectionLabel(stringResource(R.string.edit_section_details))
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
                            text = stringResource(R.string.edit_date),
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
                            text = stringResource(R.string.edit_mileage),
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
                            colors = fieldColors()
                        )
                        if (state.previousMileage != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(
                                    R.string.edit_previous_mileage,
                                    Formatters.number(state.previousMileage)
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.secondaryText
                            )
                        }
                    }

                    DividerLine()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.edit_distance_from_last),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (state.previousDate != null) {
                                Text(
                                    text = "من ${Formatters.shortDate(state.previousDate)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.secondaryText
                                )
                            }
                        }
                        Text(
                            text = state.distanceFromLast?.let {
                                stringResource(R.string.edit_distance_value, Formatters.number(it))
                            } ?: "—",
                            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                            color = if (state.distanceFromLast != null) ext.success else ext.secondaryText
                        )
                    }

                    DividerLine()

                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.edit_oil_type),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.oilType,
                            onValueChange = onOilTypeChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.edit_oil_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ext.secondaryText
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors()
                        )
                        if (state.oilSuggestions.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            // One scrollable line instead of a wrapping grid: the
                            // rest of the form stays where the eye expects it.
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                items(state.oilSuggestions, key = { it }) { suggestion ->
                                    BrandChip(
                                        label = suggestion,
                                        selected = state.oilType == suggestion,
                                        onClick = { onOilTypeChange(suggestion) }
                                    )
                                }
                            }
                        }
                    }

                    DividerLine()

                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.edit_oil_brand),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        ExposedDropdownMenuBox(
                            expanded = brandExpanded,
                            onExpandedChange = { brandExpanded = !brandExpanded }
                        ) {
                            OutlinedTextField(
                                value = state.oilBrand,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth(),
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.edit_brand_none),
                                        color = ext.secondaryText
                                    )
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = brandExpanded)
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors()
                            )
                            ExposedDropdownMenu(
                                expanded = brandExpanded,
                                onDismissRequest = { brandExpanded = false }
                            ) {
                                state.brands.forEach { brand ->
                                    DropdownMenuItem(
                                        text = { Text(brand) },
                                        onClick = {
                                            brandExpanded = false
                                            onBrandChange(brand)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                SectionLabel(stringResource(R.string.edit_section_cost))
            }

            item {
                AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.edit_cost),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.cost,
                            onValueChange = onCostChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            suffix = { Text(stringResource(R.string.dashboard_rial)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors()
                        )
                    }

                    DividerLine()

                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.edit_location),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.serviceLocation,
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
                            colors = fieldColors()
                        )
                    }
                }
            }

            item {
                SectionLabel(stringResource(R.string.edit_section_notes))
            }

            item {
                AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)) {
                    Column(Modifier.padding(vertical = 12.dp)) {
                        Text(
                            text = stringResource(R.string.edit_notes),
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.secondaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = state.notes,
                            onValueChange = onNotesChange,
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors()
                        )
                    }

                    DividerLine()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.edit_filter_changed),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = state.filterChanged,
                            onCheckedChange = onFilterChanged,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaterialTheme.colorScheme.primary,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = ext.separator
                            )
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
                    stringResource(R.string.edit_saving)
                } else {
                    stringResource(R.string.edit_save)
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
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = LocalExtendedColors.current.separator,
    focusedContainerColor = LocalExtendedColors.current.card,
    unfocusedContainerColor = LocalExtendedColors.current.card,
    cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
private fun ErrorBanner(
    error: EditError,
    previousMileage: Int?,
    onDismiss: () -> Unit
) {
    val ext = LocalExtendedColors.current
    val message = when (error) {
        EditError.REQUIRED -> stringResource(R.string.edit_error_required)
        EditError.MILEAGE_NOT_GREATER -> stringResource(
            R.string.edit_error_mileage,
            Formatters.number(previousMileage ?: 0)
        )
        EditError.FUTURE_DATE -> stringResource(R.string.edit_error_date_future)
        EditError.SAVE_FAILED -> stringResource(R.string.common_error)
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
