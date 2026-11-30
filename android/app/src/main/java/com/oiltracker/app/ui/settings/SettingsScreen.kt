package com.oiltracker.app.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.oiltracker.app.BuildConfig
import com.oiltracker.app.R
import com.oiltracker.app.data.prefs.ThemeMode
import com.oiltracker.app.ui.components.AppCard
import com.oiltracker.app.ui.components.AppCircleIcon
import com.oiltracker.app.ui.components.ConfirmDialog
import com.oiltracker.app.ui.components.DividerLine
import com.oiltracker.app.ui.components.SegmentedControl
import com.oiltracker.app.ui.components.SettingsRow
import com.oiltracker.app.ui.components.ValueEditorDialog
import com.oiltracker.app.ui.theme.LocalExtendedColors
import com.oiltracker.app.ui.util.Formatters
import java.time.LocalDate

private enum class EditField {
    OWNER_NAME,
    CAR_NAME,
    CURRENT_MILEAGE,
    INTERVAL,
    REMINDER_MONTHS
}

@Composable
fun SettingsScreen(
    state: SettingsUiState,
    viewModel: SettingsViewModel
) {
    val ext = LocalExtendedColors.current
    val snackbarHostState = remember { SnackbarHostState() }
    var editingField by remember { mutableStateOf<EditField?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.export(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.prepareImport(uri)
    }

    val messageText = when (val message = state.message) {
        SettingsMessage.Saved -> stringResource(R.string.settings_saved)
        SettingsMessage.ExportSuccess -> stringResource(R.string.settings_export_success)
        SettingsMessage.ExportError -> stringResource(R.string.settings_export_error)
        SettingsMessage.ImportError -> stringResource(R.string.settings_import_error)
        is SettingsMessage.ImportSuccess -> stringResource(
            R.string.settings_import_success,
            Formatters.number(message.count)
        )
        SettingsMessage.Cleared -> stringResource(R.string.settings_cleared)
        null -> null
    }

    LaunchedEffect(messageText) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            viewModel.clearMessage()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(
                            R.string.settings_counts,
                            Formatters.number(state.recordCount),
                            Formatters.number(state.repairCount)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.secondaryText
                    )
                }
            }

            if (state.isBusy) {
                item {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = ext.elevated
                    )
                }
            }

            item {
                SectionLabel(stringResource(R.string.settings_car_section))
            }

            item {
                AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.Person,
                        title = stringResource(R.string.settings_owner_name),
                        value = state.settings.ownerName,
                        onClick = { editingField = EditField.OWNER_NAME }
                    )
                    DividerLine()
                    SettingsRow(
                        icon = Icons.Rounded.DirectionsCar,
                        title = stringResource(R.string.settings_car_name),
                        value = state.settings.carName,
                        onClick = { editingField = EditField.CAR_NAME }
                    )
                    DividerLine()
                    SettingsRow(
                        icon = Icons.Rounded.Speed,
                        title = stringResource(R.string.settings_current_mileage),
                        value = "${Formatters.number(state.settings.currentMileage)} كم",
                        onClick = { editingField = EditField.CURRENT_MILEAGE }
                    )
                    DividerLine()
                    SettingsRow(
                        icon = Icons.Rounded.Straighten,
                        title = stringResource(R.string.settings_interval),
                        value = "${Formatters.number(state.settings.intervalKm)} كم",
                        onClick = { editingField = EditField.INTERVAL }
                    )
                    DividerLine()
                    SettingsRow(
                        icon = Icons.Rounded.CalendarMonth,
                        title = stringResource(R.string.settings_reminder_months),
                        value = monthsLabel(state.settings.reminderMonths),
                        onClick = { editingField = EditField.REMINDER_MONTHS }
                    )
                }
            }

            item {
                SectionLabel(stringResource(R.string.settings_appearance))
            }

            item {
                AppCard(contentPadding = PaddingValues(14.dp)) {
                    SegmentedControl(
                        options = listOf(
                            stringResource(R.string.settings_theme_system),
                            stringResource(R.string.settings_theme_light),
                            stringResource(R.string.settings_theme_dark)
                        ),
                        selectedIndex = when (state.settings.themeMode) {
                            ThemeMode.SYSTEM -> 0
                            ThemeMode.LIGHT -> 1
                            ThemeMode.DARK -> 2
                        },
                        onSelected = { index ->
                            viewModel.updateTheme(
                                when (index) {
                                    0 -> ThemeMode.SYSTEM
                                    1 -> ThemeMode.LIGHT
                                    else -> ThemeMode.DARK
                                }
                            )
                        }
                    )
                }
            }

            item {
                SectionLabel(stringResource(R.string.settings_data))
            }

            item {
                AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.FileDownload,
                        title = stringResource(R.string.settings_export),
                        onClick = {
                            exportLauncher.launch("oil-tracker-backup-${LocalDate.now()}.json")
                        }
                    )
                    DividerLine()
                    SettingsRow(
                        icon = Icons.Rounded.FileUpload,
                        title = stringResource(R.string.settings_import),
                        onClick = {
                            importLauncher.launch(
                                arrayOf("application/json", "text/plain", "application/octet-stream")
                            )
                        }
                    )
                    DividerLine()
                    SettingsRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = stringResource(R.string.settings_clear),
                        onClick = { showClearDialog = true },
                        showChevron = false,
                        destructive = true
                    )
                }
            }

            item {
                SectionLabel(stringResource(R.string.settings_about))
            }

            item {
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AppCircleIcon(
                            iconRes = R.drawable.ic_brand_oil_wrench,
                            tint = MaterialTheme.colorScheme.primary,
                            background = ext.blueSoft,
                            size = 46.dp
                        )
                        Spacer(Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${stringResource(R.string.settings_version)} ${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.secondaryText
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = ext.secondaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = stringResource(R.string.settings_about_text),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.settings_backup_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.secondaryText
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 90.dp)
        )
    }

    when (editingField) {
        EditField.OWNER_NAME -> ValueEditorDialog(
            title = stringResource(R.string.settings_owner_name),
            initialValue = state.settings.ownerName,
            onDismiss = { editingField = null },
            onConfirm = {
                viewModel.updateOwnerName(it)
                editingField = null
            }
        )

        EditField.CAR_NAME -> ValueEditorDialog(
            title = stringResource(R.string.settings_car_name),
            initialValue = state.settings.carName,
            onDismiss = { editingField = null },
            onConfirm = {
                viewModel.updateCarName(it)
                editingField = null
            }
        )

        EditField.CURRENT_MILEAGE -> ValueEditorDialog(
            title = stringResource(R.string.settings_current_mileage),
            initialValue = state.settings.currentMileage.toString(),
            keyboardType = KeyboardType.Number,
            suffix = stringResource(R.string.dashboard_km),
            onDismiss = { editingField = null },
            onConfirm = {
                it.toIntOrNull()?.let { value ->
                    viewModel.updateCurrentMileage(value)
                    editingField = null
                }
            }
        )

        EditField.INTERVAL -> ValueEditorDialog(
            title = stringResource(R.string.settings_interval),
            initialValue = state.settings.intervalKm.toString(),
            keyboardType = KeyboardType.Number,
            suffix = stringResource(R.string.dashboard_km),
            supportingText = stringResource(
                R.string.settings_interval_hint,
                Formatters.number(state.averageIntervalKm)
            ),
            onDismiss = { editingField = null },
            onConfirm = {
                it.toIntOrNull()?.let { value ->
                    viewModel.updateIntervalKm(value)
                    editingField = null
                }
            }
        )

        EditField.REMINDER_MONTHS -> ValueEditorDialog(
            title = stringResource(R.string.settings_reminder_months),
            initialValue = state.settings.reminderMonths.toString(),
            keyboardType = KeyboardType.Number,
            suffix = "شهر",
            onDismiss = { editingField = null },
            onConfirm = {
                it.toIntOrNull()?.let { value ->
                    viewModel.updateReminderMonths(value)
                    editingField = null
                }
            }
        )

        null -> Unit
    }

    if (showClearDialog) {
        ConfirmDialog(
            title = stringResource(R.string.settings_clear_title),
            message = stringResource(R.string.settings_clear_message),
            confirmLabel = stringResource(R.string.settings_clear_confirm),
            onConfirm = {
                showClearDialog = false
                viewModel.clearAll()
            },
            onDismiss = { showClearDialog = false }
        )
    }

    state.pendingImport?.let { backup ->
        ConfirmDialog(
            title = stringResource(R.string.settings_import_confirm_title),
            message = stringResource(
                R.string.settings_import_confirm_message
            ) + "\n\n" + if (backup.repairs == null) {
                // Legacy backup: repairs on the device stay untouched.
                stringResource(R.string.records_count, Formatters.number(backup.records.size))
            } else {
                stringResource(
                    R.string.settings_counts,
                    Formatters.number(backup.records.size),
                    Formatters.number(backup.repairs.size)
                )
            },
            confirmLabel = stringResource(R.string.settings_import_confirm),
            onConfirm = viewModel::confirmImport,
            onDismiss = viewModel::cancelImport,
            destructive = false
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

private fun monthsLabel(months: Int): String = when (months) {
    1 -> "شهر"
    2 -> "شهران"
    in 3..10 -> "$months أشهر"
    else -> "$months شهرًا"
}
