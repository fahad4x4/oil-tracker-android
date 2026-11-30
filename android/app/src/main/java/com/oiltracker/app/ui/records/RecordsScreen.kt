package com.oiltracker.app.ui.records

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oiltracker.app.R
import com.oiltracker.app.domain.model.OilRecord
import com.oiltracker.app.ui.components.AppCard
import com.oiltracker.app.ui.components.AppCircleIcon
import com.oiltracker.app.ui.components.BrandChip
import com.oiltracker.app.ui.components.CircleIconButton
import com.oiltracker.app.ui.components.ConfirmDialog
import com.oiltracker.app.ui.components.EmptyState
import com.oiltracker.app.ui.components.EmptyStateRes
import com.oiltracker.app.ui.components.LoadingScreen
import com.oiltracker.app.ui.components.RecordRow
import com.oiltracker.app.ui.theme.LocalExtendedColors
import com.oiltracker.app.ui.util.Formatters

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun RecordsScreen(
    state: RecordsUiState,
    onQueryChange: (String) -> Unit,
    onBrandChange: (String?) -> Unit,
    onRecordClick: (String) -> Unit,
    onDelete: (String) -> Unit,
    onAdd: () -> Unit
) {
    if (state.isLoading) {
        LoadingScreen()
        return
    }

    val ext = LocalExtendedColors.current
    val focusManager = LocalFocusManager.current
    var pendingDelete by remember { mutableStateOf<OilRecord?>(null) }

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
                        text = stringResource(R.string.records_title),
                        style = MaterialTheme.typography.displayLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.records_count, Formatters.number(state.records.size)),
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.secondaryText
                    )
                }
                CircleIconButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.dashboard_new_change),
                    onClick = onAdd
                )
            }
        }

        item {
            OilCostSummaryCard(
                totalCost = state.totalCost,
                averageCost = state.averageCost,
                totalRecords = state.totalRecords
            )
        }

        item {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.records_search),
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
                    unfocusedBorderColor = androidx.compose.ui.graphics.Color.Transparent,
                    focusedContainerColor = ext.card,
                    unfocusedContainerColor = ext.card,
                    cursorColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        if (state.brands.isNotEmpty()) {
            item {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BrandChip(
                        label = stringResource(R.string.records_filter_all),
                        selected = state.selectedBrand == null,
                        onClick = { onBrandChange(null) }
                    )
                    state.brands.forEach { brand ->
                        BrandChip(
                            label = brand,
                            selected = state.selectedBrand == brand,
                            onClick = {
                                onBrandChange(if (state.selectedBrand == brand) null else brand)
                            }
                        )
                    }
                }
            }
        }

        if (state.records.isEmpty()) {
            item {
                if (state.query.isNotBlank() || state.selectedBrand != null) {
                    EmptyState(
                        icon = Icons.Rounded.SearchOff,
                        title = stringResource(R.string.records_no_results),
                        subtitle = "",
                        actionLabel = stringResource(R.string.records_clear_filters),
                        onAction = {
                            onQueryChange("")
                            onBrandChange(null)
                        }
                    )
                } else {
                    EmptyStateRes(
                        iconRes = R.drawable.ic_oil_drop,
                        title = stringResource(R.string.records_empty_title),
                        subtitle = stringResource(R.string.records_empty_subtitle),
                        actionLabel = stringResource(R.string.dashboard_add_first),
                        onAction = onAdd
                    )
                }
            }
        } else {
            state.groupedByYear.forEach { (year, records) ->
                stickyHeader(key = "year-$year") {
                    YearHeader(year = year, count = records.size)
                }
                items(items = records, key = { it.id }) { record ->
                    RecordRow(
                        record = record,
                        onClick = { onRecordClick(record.id) },
                        onEdit = { onRecordClick(record.id) },
                        onDelete = { pendingDelete = record }
                    )
                }
            }
            item {
                Spacer(Modifier.height(76.dp))
            }
        }
    }

    pendingDelete?.let { record ->
        ConfirmDialog(
            title = stringResource(R.string.records_delete_title),
            message = stringResource(R.string.records_delete_message),
            confirmLabel = stringResource(R.string.common_delete),
            onConfirm = {
                onDelete(record.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun OilCostSummaryCard(
    totalCost: Double,
    averageCost: Double,
    totalRecords: Int
) {
    val ext = LocalExtendedColors.current

    AppCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppCircleIcon(
                iconRes = R.drawable.ic_oil_drop,
                tint = MaterialTheme.colorScheme.primary,
                background = ext.blueSoft,
                size = 40.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.records_total_cost),
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.secondaryText
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "${Formatters.money(totalCost)} ريال",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(
                R.string.records_total_parts,
                Formatters.number(totalRecords),
                Formatters.money(averageCost)
            ),
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText
        )
    }
}

@Composable
private fun YearHeader(year: Int, count: Int) {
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
                text = stringResource(R.string.records_year, year.toString()),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.records_count, Formatters.number(count)),
                style = MaterialTheme.typography.labelMedium,
                color = ext.secondaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
