package com.fleaudie.finora.feature.analytics.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.FinancialMetricComparison
import com.fleaudie.finora.core.model.PeriodComparison
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun AnalyticsComparisonCard(
    comparison: PeriodComparison,
    modifier: Modifier = Modifier,
) {
    val locale = LocalConfiguration.current.locales[0]

    val formatter =
        DateTimeFormatter
            .ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(locale)

    val previousPeriod = comparison.previousPeriod

    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.analytics_period_comparison),
                style = MaterialTheme.typography.titleLarge,
            )

            Text(
                text =
                    stringResource(
                        R.string.analytics_comparison_period,
                        previousPeriod.startDate.format(formatter),
                        previousPeriod.endDateInclusive.format(formatter),
                    ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AnalyticsComparisonMetric(
                label = stringResource(R.string.analytics_income),
                metric = comparison.income,
            )

            HorizontalDivider()

            AnalyticsComparisonMetric(
                label = stringResource(R.string.analytics_expenses),
                metric = comparison.expense,
                lowerIsBetter = true,
            )

            HorizontalDivider()

            AnalyticsComparisonMetric(
                label = stringResource(R.string.analytics_net_cash_flow),
                metric = comparison.netCashFlow,
            )

            HorizontalDivider()

            AnalyticsSavingsComparison(
                comparison = comparison,
            )
        }
    }
}

@Composable
private fun AnalyticsComparisonMetric(
    label: String,
    metric: FinancialMetricComparison,
    lowerIsBetter: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnalyticsComparisonAmount(
            label = label,
            metric = metric,
            modifier = Modifier.weight(1f),
        )

        AnalyticsComparisonChange(
            metric = metric,
            lowerIsBetter = lowerIsBetter,
        )
    }
}

@Composable
private fun AnalyticsComparisonAmount(
    label: String,
    metric: FinancialMetricComparison,
    modifier: Modifier = Modifier,
) {
    val unavailable =
        stringResource(R.string.analytics_unavailable)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
        )

        Text(
            text =
                formatAnalyticsMoney(
                    metric.currentAmount,
                    unavailable,
                ),
            style = MaterialTheme.typography.titleMedium,
        )

        Text(
            text =
                stringResource(
                    R.string.analytics_previous_amount,
                    formatAnalyticsMoney(
                        metric.previousAmount,
                        unavailable,
                    ),
                ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AnalyticsComparisonChange(
    metric: FinancialMetricComparison,
    lowerIsBetter: Boolean,
) {
    val unavailable =
        stringResource(R.string.analytics_unavailable)

    val change = metric.percentageChange
    val direction = change?.signum() ?: 0

    val percentage =
        formatAnalyticsPercentage(
            change,
            unavailable,
        )

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text =
                if (direction > 0) {
                    "+$percentage"
                } else {
                    percentage
                },
            color =
                analyticsComparisonColor(
                    direction = direction,
                    lowerIsBetter = lowerIsBetter,
                ),
            style = MaterialTheme.typography.titleMedium,
        )

        Text(
            text =
                formatAnalyticsMoney(
                    metric.absoluteChange,
                    unavailable,
                ),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun analyticsComparisonColor(
    direction: Int,
    lowerIsBetter: Boolean,
): androidx.compose.ui.graphics.Color {
    val favorable =
        if (lowerIsBetter) {
            direction < 0
        } else {
            direction > 0
        }

    return when {
        direction == 0 ->
            MaterialTheme.colorScheme.onSurfaceVariant

        favorable ->
            MaterialTheme.colorScheme.primary

        else ->
            MaterialTheme.colorScheme.error
    }
}

@Composable
private fun AnalyticsSavingsComparison(comparison: PeriodComparison) {
    val change = comparison.savingsRateChange

    val formattedChange =
        if (change == null) {
            stringResource(R.string.analytics_unavailable)
        } else {
            val value =
                NumberFormat
                    .getNumberInstance()
                    .apply {
                        minimumFractionDigits = 2
                        maximumFractionDigits = 2
                    }.format(change)

            val signedValue =
                if (change.signum() > 0) {
                    "+$value"
                } else {
                    value
                }

            stringResource(
                R.string.analytics_percentage_points,
                signedValue,
            )
        }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.analytics_savings_rate),
            style = MaterialTheme.typography.titleSmall,
        )

        Text(
            text = formattedChange,
            style = MaterialTheme.typography.titleMedium,
        )
    }
}
