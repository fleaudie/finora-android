package com.fleaudie.finora.feature.analytics.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.MonthlyTrendItem
import java.time.format.DateTimeFormatter

private const val BAR_WIDTH_RATIO = 0.28f
private const val DIMMED_BAR_ALPHA = 0.35f
private const val GRID_LINE_COUNT = 5

@Composable
fun AnalyticsMonthlyTrendsCard(
    trends: List<MonthlyTrendItem>,
    modifier: Modifier = Modifier,
) {
    var selectedIndex by remember(trends) {
        mutableIntStateOf(trends.lastIndex)
    }

    val incomeColor = MaterialTheme.colorScheme.primary
    val expenseColor = MaterialTheme.colorScheme.error

    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text =
                    stringResource(
                        R.string.analytics_monthly_trends_description,
                    ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (trends.isNotEmpty()) {
                AnalyticsMonthlyBarChart(
                    trends = trends,
                    selectedIndex = selectedIndex,
                    incomeColor = incomeColor,
                    expenseColor = expenseColor,
                )

                AnalyticsMonthSelector(
                    trends = trends,
                    selectedIndex = selectedIndex,
                    onSelect = { selectedIndex = it },
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = stringResource(R.string.analytics_income),
                        color = incomeColor,
                        style = MaterialTheme.typography.labelMedium,
                    )

                    Text(
                        text = stringResource(R.string.analytics_expenses),
                        color = expenseColor,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }

                trends.getOrNull(selectedIndex)?.let {
                    AnalyticsTrendDetails(trend = it)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsMonthlyBarChart(
    trends: List<MonthlyTrendItem>,
    selectedIndex: Int,
    incomeColor: Color,
    expenseColor: Color,
) {
    val gridColor =
        MaterialTheme.colorScheme.outlineVariant

    val maxAmount = calculateMaxTrendAmount(trends)

    Canvas(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(180.dp),
    ) {
        drawAnalyticsGrid(gridColor)

        drawAnalyticsTrendBars(
            trends = trends,
            selectedIndex = selectedIndex,
            maxAmount = maxAmount,
            incomeColor = incomeColor,
            expenseColor = expenseColor,
        )
    }
}

private fun calculateMaxTrendAmount(trends: List<MonthlyTrendItem>): Double =
    trends
        .maxOfOrNull { trend ->
            maxOf(
                trend.summary.totalIncome
                    ?.amountInMinorUnits ?: 0L,
                trend.summary.totalExpense
                    ?.amountInMinorUnits ?: 0L,
            )
        }.let { it ?: 0L }
        .coerceAtLeast(1L)
        .toDouble()

private fun DrawScope.drawAnalyticsGrid(gridColor: Color) {
    repeat(GRID_LINE_COUNT) { index ->
        val y =
            size.height * index / (GRID_LINE_COUNT - 1)

        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
        )
    }
}

private fun DrawScope.drawAnalyticsTrendBars(
    trends: List<MonthlyTrendItem>,
    selectedIndex: Int,
    maxAmount: Double,
    incomeColor: Color,
    expenseColor: Color,
) {
    if (trends.isEmpty()) return

    val groupWidth = size.width / trends.size
    val barWidth = groupWidth * BAR_WIDTH_RATIO

    trends.forEachIndexed { index, trend ->
        val alpha =
            if (index == selectedIndex) {
                1f
            } else {
                DIMMED_BAR_ALPHA
            }

        val centerX =
            groupWidth * index + groupWidth / 2f

        drawAnalyticsBar(
            amount =
                trend.summary.totalIncome
                    ?.amountInMinorUnits,
            maxAmount = maxAmount,
            x = centerX - barWidth,
            barWidth = barWidth,
            color = incomeColor.copy(alpha = alpha),
        )

        drawAnalyticsBar(
            amount =
                trend.summary.totalExpense
                    ?.amountInMinorUnits,
            maxAmount = maxAmount,
            x = centerX,
            barWidth = barWidth,
            color = expenseColor.copy(alpha = alpha),
        )
    }
}

private fun DrawScope.drawAnalyticsBar(
    amount: Long?,
    maxAmount: Double,
    x: Float,
    barWidth: Float,
    color: Color,
) {
    if (amount == null || amount <= 0L) return

    val barHeight =
        (amount / maxAmount * size.height).toFloat()

    drawRoundRect(
        color = color,
        topLeft =
            Offset(
                x = x,
                y = size.height - barHeight,
            ),
        size = Size(barWidth, barHeight),
        cornerRadius = CornerRadius(4.dp.toPx()),
    )
}

@Composable
private fun AnalyticsMonthSelector(
    trends: List<MonthlyTrendItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val locale = LocalConfiguration.current.locales[0]

    val formatter =
        DateTimeFormatter.ofPattern(
            "MMM",
            locale,
        )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        trends.forEachIndexed { index, trend ->
            FilterChip(
                selected = selectedIndex == index,
                onClick = { onSelect(index) },
                label = {
                    Text(
                        text = trend.month.format(formatter),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AnalyticsTrendDetails(trend: MonthlyTrendItem) {
    val unavailable =
        stringResource(R.string.analytics_unavailable)

    val locale = LocalConfiguration.current.locales[0]

    val monthLabel =
        trend.month.format(
            DateTimeFormatter.ofPattern(
                "LLLL yyyy",
                locale,
            ),
        )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = monthLabel,
            style = MaterialTheme.typography.titleMedium,
        )

        AnalyticsTrendValue(
            label = stringResource(R.string.analytics_income),
            value =
                formatAnalyticsMoney(
                    trend.summary.totalIncome,
                    unavailable,
                ),
        )

        AnalyticsTrendValue(
            label = stringResource(R.string.analytics_expenses),
            value =
                formatAnalyticsMoney(
                    trend.summary.totalExpense,
                    unavailable,
                ),
        )

        AnalyticsTrendValue(
            label = stringResource(R.string.analytics_net_cash_flow),
            value =
                formatAnalyticsMoney(
                    trend.summary.netCashFlow,
                    unavailable,
                ),
        )
    }
}

@Composable
private fun AnalyticsTrendValue(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
