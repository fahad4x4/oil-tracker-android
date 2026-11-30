package com.oiltracker.app.ui.repairs

import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oiltracker.app.R
import com.oiltracker.app.domain.RepairStats
import com.oiltracker.app.domain.model.RepairRecord
import com.oiltracker.app.ui.components.AppCard
import com.oiltracker.app.ui.components.AppCircleIcon
import com.oiltracker.app.ui.components.CircleIconButton
import com.oiltracker.app.ui.components.ConfirmDialog
import com.oiltracker.app.ui.components.DividerLine
import com.oiltracker.app.ui.components.EmptyState
import com.oiltracker.app.ui.components.EmptyStateRes
import com.oiltracker.app.ui.components.LoadingScreen
import com.oiltracker.app.ui.theme.LocalExtendedColors
import com.oiltracker.app.ui.util.Formatters

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RepairsScreen(
    state: RepairsUiState,
    onQueryChange: (String) -> Unit,
    onRepairClick: (String) -> Unit,
    onDelete: (String) -> Unit,
    onAdd: () -> Unit
) {
    if (state.isLoading) {
        LoadingScreen()
        return
    }

    val ext = LocalExtendedColors.current
    val focusManager = LocalFocusManager.current
    var pendingDelete by remember { mutableStateOf<RepairRecord?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.repairs_title),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(
                            R.string.repairs_count,
                            Formatters.number(state.repairs.size)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.secondaryText
                    )
                }
                CircleIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.repairs_add),
                    onClick = onAdd
                )
            }
        }

        if (state.repairs.isEmpty() && state.query.isBlank()) {
            item {
                EmptyStateRes(
                    iconRes = R.drawable.ic_wrench,
                    title = stringResource(R.string.repairs_empty_title),
                    subtitle = stringResource(R.string.repairs_empty_subtitle),
                    actionLabel = stringResource(R.string.repairs_add),
                    onAction = onAdd
                )
            }
            return@LazyColumn
        }

        item {
            RepairsSummaryCard(state.stats)
        }

        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.repairs_search),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.secondaryText
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = ext.secondaryText
                    )
                },
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = ext.card,
                    unfocusedContainerColor = ext.card,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        if (state.repairs.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = stringResource(R.string.repairs_no_results),
                    subtitle = "",
                    actionLabel = stringResource(R.string.records_clear_filters),
                    onAction = { onQueryChange("") }
                )
            }
        } else {
            state.groupedByYear.forEach { (year, repairs) ->
                stickyHeader(key = "repair-year-$year") {
                    RepairYearHeader(year = year, count = repairs.size)
                }
                items(items = repairs, key = { it.id }) { repair ->
                    RepairRow(
                        repair = repair,
                        onClick = { onRepairClick(repair.id) },
                        onEdit = { onRepairClick(repair.id) },
                        onDelete = { pendingDelete = repair }
                    )
                }
            }
            item {
                Spacer(Modifier.height(76.dp))
            }
        }
    }

    pendingDelete?.let { repair ->
        ConfirmDialog(
            title = stringResource(R.string.repairs_delete_title),
            message = stringResource(R.string.repairs_delete_message),
            confirmLabel = stringResource(R.string.common_delete),
            onConfirm = {
                onDelete(repair.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun RepairsSummaryCard(stats: RepairStats) {
    val ext = LocalExtendedColors.current
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppCircleIcon(
                iconRes = R.drawable.ic_wrench,
                tint = MaterialTheme.colorScheme.primary,
                background = ext.blueSoft,
                size = 40.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.repairs_total_cost),
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.secondaryText
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${Formatters.money(stats.totalCost)} ريال",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(14.dp))
        DividerLine()
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            CostBreakdown(
                label = stringResource(R.string.repairs_parts_total),
                value = Formatters.money(stats.totalParts),
                modifier = Modifier.weight(1f)
            )
            CostBreakdown(
                label = stringResource(R.string.repairs_labor_total),
                value = Formatters.money(stats.totalLabor),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CostBreakdown(label: String, value: String, modifier: Modifier = Modifier) {
    val ext = LocalExtendedColors.current
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = "$value ريال",
            style = MaterialTheme.typography.bodyLarge.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RepairRow(
    repair: RepairRecord,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalExtendedColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    AppCard(onClick = onClick, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppCircleIcon(
                iconRes = R.drawable.ic_wrench,
                tint = ext.warning,
                background = ext.warning.copy(alpha = 0.12f),
                size = 42.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = repair.repairType,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = buildString {
                        append(Formatters.shortDate(repair.repairDate))
                        if (repair.location.isNotBlank()) {
                            append("  •  ")
                            append(repair.location)
                        }
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = costLine(
                        parts = repair.partsCost,
                        labor = repair.laborCost
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = ext.secondaryText,
                    maxLines = 1
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${Formatters.money(repair.totalCost)} ريال",
                style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                color = MaterialTheme.colorScheme.onSurface
            )
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.common_more),
                        tint = ext.secondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.common_edit)) },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.common_delete),
                                color = ext.danger
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = null,
                                tint = ext.danger
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

/** Cost breakdown for a row: only the parts that actually cost something. */
@Composable
private fun costLine(parts: Double, labor: Double): String {
    val items = buildList {
        if (parts > 0.0) {
            add(stringResource(R.string.repairs_parts_short, Formatters.money(parts)))
        }
        if (labor > 0.0) {
            add(stringResource(R.string.repairs_labor_short, Formatters.money(labor)))
        }
    }
    return if (items.isEmpty()) "—" else items.joinToString("  •  ")
}

@Composable
private fun RepairYearHeader(year: Int, count: Int) {
    val ext = LocalExtendedColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 12.dp, bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.repairs_year, year.toString()),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.repairs_count, Formatters.number(count)),
                style = MaterialTheme.typography.labelMedium,
                color = ext.secondaryText
            )
        }
    }
}
