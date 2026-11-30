package com.oiltracker.app.ui.stats

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oiltracker.app.R
import com.oiltracker.app.domain.OilStats
import com.oiltracker.app.domain.RepairStats
import com.oiltracker.app.ui.components.AppCard
import com.oiltracker.app.ui.components.AppCircleIcon
import com.oiltracker.app.ui.components.BarChart
import com.oiltracker.app.ui.components.ChartBar
import com.oiltracker.app.ui.components.DistributionList
import com.oiltracker.app.ui.components.DividerLine
import com.oiltracker.app.ui.components.EmptyStateRes
import com.oiltracker.app.ui.components.LoadingScreen
import com.oiltracker.app.ui.components.SegmentedControl
import com.oiltracker.app.ui.theme.LocalExtendedColors
import com.oiltracker.app.ui.util.Formatters

private val Blue = Color(0xFF007AFF)
private val Green = Color(0xFF34C759)
private val Orange = Color(0xFFFF9500)
private val Red = Color(0xFFFF3B30)
private val Purple = Color(0xFFAF52DE)

private const val REPAIRS_TAB = 3

@Composable
fun StatsScreen(state: StatsUiState) {
    if (state.isLoading) {
        LoadingScreen()
        return
    }

    val ext = LocalExtendedColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.stats_overview),
        stringResource(R.string.stats_costs),
        stringResource(R.string.stats_distances),
        stringResource(R.string.stats_repairs)
    )

    // The subtitle must describe the tab that is showing, not always the oil
    // record count.
    val subtitle = if (selectedTab == REPAIRS_TAB) {
        stringResource(R.string.repairs_count, Formatters.number(state.repairStats.totalRepairs))
    } else {
        stringResource(R.string.records_count, Formatters.number(state.stats.totalChanges))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
                Text(
                    text = stringResource(R.string.stats_title),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.secondaryText
                )
            }
        }

        item {
            SegmentedControl(
                options = tabs,
                selectedIndex = selectedTab,
                onSelected = { selectedTab = it }
            )
        }

        if (selectedTab == REPAIRS_TAB) {
            if (state.repairs.isEmpty()) {
                item {
                    EmptyStateRes(
                        iconRes = R.drawable.ic_wrench,
                        title = stringResource(R.string.stats_no_repairs),
                        subtitle = ""
                    )
                }
                return@LazyColumn
            }
            repairsContent(state.repairStats)
        } else {
            if (state.records.isEmpty()) {
                item {
                    EmptyStateRes(
                        iconRes = R.drawable.ic_oil_drop,
                        title = stringResource(R.string.stats_no_data),
                        subtitle = ""
                    )
                }
                return@LazyColumn
            }

            when (selectedTab) {
                0 -> overviewContent(state.stats)
                1 -> costsContent(state.stats)
                else -> distancesContent(state.stats)
            }
        }

        item {
            Spacer(Modifier.height(76.dp))
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.overviewContent(stats: OilStats) {
    item {
        MetricGrid(
            first = Metric(
                iconRes = R.drawable.ic_oil_can,
                value = Formatters.money(stats.totalCost),
                label = stringResource(R.string.stats_total_cost),
                tint = Blue
            ),
            second = Metric(
                iconRes = R.drawable.ic_oil_drop,
                value = Formatters.number(stats.totalChanges),
                label = stringResource(R.string.stats_total_changes),
                tint = Orange
            )
        )
    }
    item {
        MetricGrid(
            first = Metric(
                iconRes = R.drawable.ic_speed,
                value = Formatters.number(stats.averageIntervalKm),
                label = stringResource(R.string.stats_avg_interval),
                tint = Green
            ),
            second = Metric(
                iconRes = R.drawable.ic_gear,
                value = Formatters.decimal(stats.costPerKm, 3),
                label = stringResource(R.string.stats_cost_per_km),
                tint = Purple
            )
        )
    }
    item { CostChartCard(stats) }
    item { BrandDistributionCard(stats) }
    if (stats.locationCounts.isNotEmpty()) {
        item { LocationDistributionCard(stats) }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.costsContent(stats: OilStats) {
    item {
        MetricGrid(
            first = Metric(
                iconRes = R.drawable.ic_oil_can,
                value = "${Formatters.money(stats.totalCost)} ريال",
                label = stringResource(R.string.stats_total_cost),
                tint = Blue
            ),
            second = Metric(
                iconRes = R.drawable.ic_oil_can,
                value = "${Formatters.money(stats.averageCost)} ريال",
                label = stringResource(R.string.stats_avg_cost),
                tint = Green
            )
        )
    }
    item {
        DetailCard(
            rows = listOf(
                DetailRow(
                    label = stringResource(R.string.stats_highest_cost),
                    value = "${Formatters.money(stats.highestCost)} ريال",
                    tint = Red
                ),
                DetailRow(
                    label = stringResource(R.string.stats_lowest_cost),
                    value = "${Formatters.money(stats.lowestCost)} ريال"
                ),
                DetailRow(
                    label = stringResource(R.string.stats_this_year),
                    value = "${Formatters.number(stats.changesThisYear)} سجل • " +
                        "${Formatters.money(stats.costThisYear)} ريال"
                )
            )
        )
    }
    item { CostChartCard(stats) }
}

private fun androidx.compose.foundation.lazy.LazyListScope.distancesContent(stats: OilStats) {
    item {
        MetricGrid(
            first = Metric(
                iconRes = R.drawable.ic_tire,
                value = "${Formatters.number(stats.totalDistanceKm)} كم",
                label = stringResource(R.string.stats_total_distance),
                tint = Blue
            ),
            second = Metric(
                iconRes = R.drawable.ic_speed,
                value = "${Formatters.number(stats.averageIntervalKm)} كم",
                label = stringResource(R.string.stats_avg_interval),
                tint = Green
            )
        )
    }
    item {
        DetailCard(
            rows = listOf(
                DetailRow(
                    label = stringResource(R.string.stats_avg_days),
                    value = "${Formatters.number(stats.averageIntervalDays)} يوم"
                ),
                DetailRow(
                    label = stringResource(R.string.stats_last_interval),
                    value = stats.lastIntervalKm
                        ?.let { "${Formatters.number(it)} كم" } ?: "—"
                )
            )
        )
    }
    item { IntervalChartCard(stats) }
}

private fun androidx.compose.foundation.lazy.LazyListScope.repairsContent(stats: RepairStats) {
    item {
        MetricGrid(
            first = Metric(
                iconRes = R.drawable.ic_wrench,
                value = Formatters.number(stats.totalRepairs),
                label = stringResource(R.string.stats_repairs_count),
                tint = Orange
            ),
            second = Metric(
                iconRes = R.drawable.ic_oil_can,
                value = "${Formatters.money(stats.totalCost)} ريال",
                label = stringResource(R.string.stats_repairs_total),
                tint = Blue
            )
        )
    }
    item {
        MetricGrid(
            first = Metric(
                iconRes = R.drawable.ic_gear,
                value = "${Formatters.money(stats.totalParts)} ريال",
                label = stringResource(R.string.stats_repairs_parts),
                tint = Green
            ),
            second = Metric(
                iconRes = R.drawable.ic_wrench,
                value = "${Formatters.money(stats.totalLabor)} ريال",
                label = stringResource(R.string.stats_repairs_labor),
                tint = Purple
            )
        )
    }
    item {
        DetailCard(
            rows = listOf(
                DetailRow(
                    label = stringResource(R.string.stats_repairs_avg),
                    value = "${Formatters.money(stats.averageCost)} ريال"
                ),
                DetailRow(
                    label = stringResource(R.string.stats_repairs_this_year),
                    value = "${Formatters.number(stats.repairsThisYear)} • " +
                        "${Formatters.money(stats.costThisYear)} ريال"
                )
            )
        )
    }
    item { RepairCostChartCard(stats) }
    if (stats.typeCounts.isNotEmpty()) {
        item { RepairTypesCard(stats) }
    }
}

@Composable
private fun MetricGrid(first: Metric, second: Metric) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MetricCard(metric = first, modifier = Modifier.weight(1f))
        MetricCard(metric = second, modifier = Modifier.weight(1f))
    }
}

private data class Metric(
    @DrawableRes val iconRes: Int,
    val value: String,
    val label: String,
    val tint: Color
)

@Composable
private fun MetricCard(metric: Metric, modifier: Modifier = Modifier) {
    val ext = LocalExtendedColors.current
    AppCard(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        AppCircleIcon(
            iconRes = metric.iconRes,
            tint = metric.tint,
            background = metric.tint.copy(alpha = 0.12f),
            size = 32.dp
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = metric.value,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = metric.label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private data class DetailRow(
    val label: String,
    val value: String,
    val tint: Color? = null
)

/**
 * Plain label/value rows for secondary figures. Deliberately icon-free: it keeps
 * the icon vocabulary to one language and stops the same glyph repeating three
 * times in one grid.
 */
@Composable
private fun DetailCard(rows: List<DetailRow>) {
    val ext = LocalExtendedColors.current
    AppCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp)) {
        rows.forEachIndexed { index, row ->
            if (index > 0) DividerLine()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = row.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.secondaryText,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = row.value,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = row.tint ?: MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun CostChartCard(stats: OilStats) {
    AppCard {
        Text(
            text = stringResource(R.string.stats_cost_chart),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(16.dp))
        val bars = stats.costPoints.takeLast(8).map { point ->
            ChartBar(
                label = Formatters.chartMonth(point.date),
                value = point.amount.toFloat(),
                valueLabel = Formatters.money(point.amount)
            )
        }
        BarChart(
            bars = bars,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun IntervalChartCard(stats: OilStats) {
    AppCard {
        Text(
            text = stringResource(R.string.stats_interval_chart),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(16.dp))
        val bars = stats.intervalPoints.takeLast(8).map { point ->
            ChartBar(
                label = Formatters.chartMonth(point.date),
                value = point.km.toFloat(),
                valueLabel = Formatters.number(point.km)
            )
        }
        BarChart(
            bars = bars,
            color = LocalExtendedColors.current.success,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun RepairCostChartCard(stats: RepairStats) {
    AppCard {
        Text(
            text = stringResource(R.string.stats_repairs_chart),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(16.dp))
        val bars = stats.costPoints.takeLast(8).map { point ->
            ChartBar(
                label = Formatters.chartMonth(point.date),
                value = point.amount.toFloat(),
                valueLabel = Formatters.money(point.amount)
            )
        }
        BarChart(
            bars = bars,
            color = LocalExtendedColors.current.warning,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun BrandDistributionCard(stats: OilStats) {
    val ext = LocalExtendedColors.current
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppCircleIcon(
                iconRes = R.drawable.ic_oil_drop,
                tint = ext.warning,
                background = ext.warning.copy(alpha = 0.12f),
                size = 32.dp
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = stringResource(R.string.stats_brands),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(16.dp))
        DistributionList(items = stats.brandCounts, color = ext.warning)
    }
}

@Composable
private fun LocationDistributionCard(stats: OilStats) {
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppCircleIcon(
                iconRes = R.drawable.ic_garage,
                tint = MaterialTheme.colorScheme.primary,
                background = LocalExtendedColors.current.blueSoft,
                size = 32.dp
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = stringResource(R.string.stats_locations),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(16.dp))
        DistributionList(
            items = stats.locationCounts,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun RepairTypesCard(stats: RepairStats) {
    val ext = LocalExtendedColors.current
    AppCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppCircleIcon(
                iconRes = R.drawable.ic_wrench,
                tint = ext.warning,
                background = ext.warning.copy(alpha = 0.12f),
                size = 32.dp
            )
            Spacer(Modifier.size(10.dp))
            Text(
                text = stringResource(R.string.stats_repairs_types),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.height(16.dp))
        DistributionList(items = stats.typeCounts, color = ext.warning)
    }
}
