package com.oiltracker.app.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.oiltracker.app.R
import com.oiltracker.app.domain.model.Reminder
import com.oiltracker.app.domain.model.ReminderLevel
import com.oiltracker.app.ui.components.AppCard
import com.oiltracker.app.ui.components.CircleIconButton
import com.oiltracker.app.ui.components.EmptyStateRes
import com.oiltracker.app.ui.components.LoadingScreen
import com.oiltracker.app.ui.components.ProgressRing
import com.oiltracker.app.ui.theme.HeroGradientEnd
import com.oiltracker.app.ui.theme.HeroGradientStart
import com.oiltracker.app.ui.theme.LocalExtendedColors
import com.oiltracker.app.ui.theme.NumberTextStyle
import com.oiltracker.app.ui.util.Formatters
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun DashboardScreen(
    state: DashboardUiState,
    onAdd: () -> Unit
) {
    if (state.isLoading) {
        LoadingScreen()
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            DashboardHeader(
                ownerName = state.ownerName,
                carName = state.car.name,
                onAdd = onAdd
            )
        }

        if (state.records.isEmpty()) {
            item {
                EmptyStateRes(
                    iconRes = R.drawable.ic_oil_drop,
                    title = stringResource(R.string.dashboard_no_records),
                    subtitle = stringResource(R.string.records_empty_subtitle),
                    actionLabel = stringResource(R.string.dashboard_add_first),
                    onAction = onAdd
                )
            }
            item {
                Spacer(Modifier.height(76.dp))
            }
            return@LazyColumn
        }

        item {
            HeroCard(
                odometer = state.car.currentMileage,
                reminder = state.reminder
            )
        }

        item {
            SpendCard(
                totalSpent = state.totalSpent,
                oilCost = state.stats.totalCost,
                repairCost = state.repairStats.totalCost,
                changes = state.stats.totalChanges,
                averageInterval = state.stats.averageIntervalKm,
                costPerKm = state.costPerKm,
                spendThisYear = state.spendThisYear,
                repairShare = state.repairShare
            )
        }

        item {
            Spacer(Modifier.height(76.dp))
        }
    }
}

@Composable
private fun DashboardHeader(ownerName: String, carName: String, onAdd: () -> Unit) {
    val ext = LocalExtendedColors.current
    val hour = LocalTime.now().hour
    val salutation = if (hour < 12) {
        stringResource(R.string.dashboard_greeting_morning)
    } else {
        stringResource(R.string.dashboard_greeting_evening)
    }
    val greeting = if (ownerName.isBlank()) {
        salutation
    } else {
        stringResource(R.string.dashboard_greeting_named, salutation, ownerName)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.labelMedium,
                color = ext.secondaryText
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = carName,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = Formatters.weekdayDate(LocalDate.now()),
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

/**
 * The one thing the home screen exists to answer: how far the car has gone, and
 * when the next oil change is due.
 */
@Composable
private fun HeroCard(odometer: Int, reminder: Reminder) {
    val ext = LocalExtendedColors.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(HeroGradientStart, HeroGradientEnd)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.width * 0.42f,
                center = Offset(size.width * 0.06f, size.height * 0.02f)
            )
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.dashboard_odometer),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = Formatters.number(odometer),
                            style = NumberTextStyle,
                            color = Color.White
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.dashboard_km),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
                ProgressRing(
                    progress = reminder.progress,
                    size = 60.dp,
                    strokeWidth = 6.dp,
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.20f)
                ) {
                    Text(
                        text = Formatters.percent(reminder.progress),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.18f))
            )
            Spacer(Modifier.height(14.dp))

            // One line for the due point, one line for how far away it is.
            Text(
                text = stringResource(R.string.dashboard_next_change),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = nextChangeLine(reminder),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HeroStatusPill(
                    text = stringResource(reminderLevelLabel(reminder.overallLevel))
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = remainingLine(reminder),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

        }
    }
}

/** White-on-blue pill: the shared StatusPill is too faint on the gradient. */
@Composable
private fun HeroStatusPill(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.20f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun nextChangeLine(reminder: Reminder): String {
    val mileage = reminder.nextMileage
        ?.let { Formatters.number(it) }
    val date = reminder.nextDate
        ?.let { Formatters.shortDate(it) }
    return listOfNotNull(
        mileage?.let { "$it كم" },
        date
    ).joinToString("  •  ").ifBlank { "—" }
}

@Composable
private fun remainingLine(reminder: Reminder): String {
    val km = reminder.remainingKm
    val days = reminder.daysRemaining
    if (km == null && days == null) return "—"
    return when {
        km == null -> stringResource(
            R.string.dashboard_remaining_days,
            Formatters.number(kotlin.math.abs(days ?: 0L))
        )
        days == null -> stringResource(
            R.string.dashboard_remaining_km,
            Formatters.number(kotlin.math.abs(km))
        )
        km >= 0 && days >= 0 -> stringResource(
            R.string.dashboard_remaining_both,
            Formatters.number(km),
            Formatters.number(days)
        )
        else -> stringResource(
            R.string.dashboard_overdue_both,
            Formatters.number(kotlin.math.abs(km)),
            Formatters.number(kotlin.math.abs(days))
        )
    }
}

private fun reminderLevelLabel(level: ReminderLevel): Int = when (level) {
    ReminderLevel.GOOD -> R.string.dashboard_good
    ReminderLevel.SOON -> R.string.dashboard_due_soon
    ReminderLevel.OVERDUE -> R.string.dashboard_overdue
    ReminderLevel.UNKNOWN -> R.string.dashboard_unknown
}

/**
 * Spending summary. Two figures, each with a quiet breakdown underneath, so the
 * numbers read as a hierarchy instead of a wall of tiles.
 */
@Composable
private fun SpendCard(
    totalSpent: Double,
    oilCost: Double,
    repairCost: Double,
    changes: Int,
    averageInterval: Int,
    costPerKm: Double,
    spendThisYear: Double,
    repairShare: Float
) {
    val ext = LocalExtendedColors.current
    // Round the repair share once, then derive the oil share from it, so the two
    // percentages always add up to 100.
    val repairPercent = (repairShare * 100f).toInt().coerceIn(0, 100)

    AppCard(contentPadding = PaddingValues(18.dp)) {
        Text(
            text = stringResource(R.string.dashboard_total_spent),
            style = MaterialTheme.typography.labelMedium,
            color = ext.secondaryText
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = Formatters.money(totalSpent),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = MaterialTheme.typography.displayLarge.fontSize,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = stringResource(R.string.dashboard_rial),
                style = MaterialTheme.typography.bodyMedium,
                color = ext.secondaryText,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(
                R.string.dashboard_total_spent_hint,
                Formatters.money(oilCost),
                Formatters.money(repairCost)
            ),
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText
        )

        // Where the money went: one proportional bar reads faster than two numbers.
        if (totalSpent > 0.0 && repairCost > 0.0) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f - repairShare)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primary)
                )
                Box(
                    modifier = Modifier
                        .weight(repairShare.coerceAtLeast(0.001f))
                        .fillMaxHeight()
                        .background(ext.warning)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.dashboard_split_legend,
                    Formatters.number(100 - repairPercent),
                    Formatters.number(repairPercent)
                ),
                style = MaterialTheme.typography.labelSmall,
                color = ext.secondaryText
            )
        }

        Spacer(Modifier.height(14.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(ext.separator)
        )
        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            SummaryStat(
                label = stringResource(R.string.dashboard_changes_count),
                value = Formatters.number(changes),
                modifier = Modifier.weight(1f)
            )
            SummaryStat(
                label = stringResource(R.string.dashboard_avg_interval),
                value = stringResource(
                    R.string.dashboard_km_value,
                    Formatters.number(averageInterval)
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            SummaryStat(
                label = stringResource(R.string.dashboard_cost_per_km),
                value = Formatters.decimal(costPerKm, 3),
                modifier = Modifier.weight(1f)
            )
            SummaryStat(
                label = stringResource(R.string.dashboard_this_year_spend),
                value = stringResource(
                    R.string.dashboard_rial_value,
                    Formatters.money(spendThisYear)
                ),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummaryStat(label: String, value: String, modifier: Modifier = Modifier) {
    val ext = LocalExtendedColors.current
    Column(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ext.secondaryText,
            maxLines = 1
        )
    }
}
