package com.fleaudie.finora.feature.analytics.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CategoryBreakdownItem

private const val FULL_CIRCLE = 360f
private const val START_ANGLE = -90f
private const val DIMMED_ALPHA = 0.25f

private const val CHART_GREEN = 0xFF4CAF80
private const val CHART_AMBER = 0xFFE0A458
private const val CHART_PURPLE = 0xFF9C83CC
private const val CHART_BLUE = 0xFF5BA8C8
private const val CHART_PINK = 0xFFCC7896
private const val CHART_GRAY = 0xFF8795A1

@Composable
fun AnalyticsBreakdownCard(
    title: String,
    items: List<CategoryBreakdownItem>,
    modifier: Modifier = Modifier,
) {
    var selectedCategoryId by remember(items) {
        mutableStateOf<String?>(null)
    }

    val colors = analyticsChartColors()

    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )

            if (items.isEmpty()) {
                Text(
                    text = stringResource(R.string.analytics_no_breakdown),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    AnalyticsDonutChart(
                        items = items,
                        colors = colors,
                        selectedCategoryId = selectedCategoryId,
                    )

                    Text(
                        text = items.size.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }

                items.forEachIndexed { index, item ->
                    AnalyticsBreakdownRow(
                        item = item,
                        color = colors[index % colors.size],
                        selected = selectedCategoryId == item.categoryId,
                        onClick = {
                            selectedCategoryId =
                                if (selectedCategoryId == item.categoryId) {
                                    null
                                } else {
                                    item.categoryId
                                }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsDonutChart(
    items: List<CategoryBreakdownItem>,
    colors: List<Color>,
    selectedCategoryId: String?,
) {
    val totalPercentage =
        items.sumOf { it.percentage.toDouble() }

    Canvas(
        modifier = Modifier.size(180.dp),
    ) {
        if (totalPercentage > 0.0) {
            val strokeWidth = 24.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val inset = strokeWidth / 2f

            var startAngle = START_ANGLE

            items.forEachIndexed { index, item ->
                val sweepAngle =
                    (
                        item.percentage.toDouble() /
                            totalPercentage * FULL_CIRCLE
                    ).toFloat()

                val alpha =
                    if (
                        selectedCategoryId == null ||
                        selectedCategoryId == item.categoryId
                    ) {
                        1f
                    } else {
                        DIMMED_ALPHA
                    }

                drawArc(
                    color =
                        colors[index % colors.size]
                            .copy(alpha = alpha),
                    startAngle = startAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth),
                )

                startAngle += sweepAngle
            }
        }
    }
}

@Composable
private fun AnalyticsBreakdownRow(
    item: CategoryBreakdownItem,
    color: Color,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val background =
        if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            Color.Transparent
        }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = background,
                    shape = MaterialTheme.shapes.medium,
                ).clickable(onClick = onClick)
                .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(12.dp)
                    .background(color, CircleShape),
        )

        AnalyticsBreakdownCategoryDetails(
            item = item,
            modifier = Modifier.weight(1f),
        )

        AnalyticsBreakdownAmountDetails(
            item = item,
        )
    }
}

@Composable
private fun AnalyticsBreakdownCategoryDetails(
    item: CategoryBreakdownItem,
    modifier: Modifier = Modifier,
) {
    val categoryName =
        item.category?.name
            ?: stringResource(R.string.analytics_unknown_category)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = categoryName,
            style = MaterialTheme.typography.titleSmall,
        )

        Text(
            text =
                stringResource(
                    R.string.analytics_transaction_count,
                    item.transactionCount,
                ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AnalyticsBreakdownAmountDetails(item: CategoryBreakdownItem) {
    val unavailable =
        stringResource(R.string.analytics_unavailable)

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text =
                formatAnalyticsMoney(
                    item.totalAmount,
                    unavailable,
                ),
            style = MaterialTheme.typography.titleSmall,
        )

        Text(
            text =
                formatAnalyticsPercentage(
                    item.percentage,
                    unavailable,
                ),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun analyticsChartColors(): List<Color> =
    listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.tertiary,
        Color(CHART_GREEN),
        Color(CHART_AMBER),
        Color(CHART_PURPLE),
        Color(CHART_BLUE),
        Color(CHART_PINK),
        Color(CHART_GRAY),
    )
