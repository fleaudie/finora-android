package com.fleaudie.finora.feature.analytics.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CashFlowSummary

@Composable
fun AnalyticsSummaryCard(
    summary: CashFlowSummary,
    modifier: Modifier = Modifier,
) {
    val unavailable =
        stringResource(R.string.analytics_unavailable)

    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.analytics_net_cash_flow),
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text =
                    formatAnalyticsMoney(
                        summary.netCashFlow,
                        unavailable,
                    ),
                style = MaterialTheme.typography.headlineMedium,
                color =
                    if (
                        (summary.netCashFlow?.amountInMinorUnits ?: 0L) < 0L
                    ) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AnalyticsSummaryMetric(
                    label = stringResource(R.string.analytics_income),
                    value =
                        formatAnalyticsMoney(
                            summary.totalIncome,
                            unavailable,
                        ),
                    modifier = Modifier.weight(1f),
                )

                AnalyticsSummaryMetric(
                    label = stringResource(R.string.analytics_expenses),
                    value =
                        formatAnalyticsMoney(
                            summary.totalExpense,
                            unavailable,
                        ),
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider()

            AnalyticsSavingsRate(summary = summary)
        }
    }
}

@Composable
private fun AnalyticsSummaryMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
        )
    }
}

@Composable
private fun AnalyticsSavingsRate(summary: CashFlowSummary) {
    val unavailable =
        stringResource(R.string.analytics_unavailable)

    val savingsRate = summary.savingsRate

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(R.string.analytics_savings_rate),
                style = MaterialTheme.typography.titleMedium,
            )

            Text(
                text =
                    formatAnalyticsPercentage(
                        savingsRate,
                        unavailable,
                    ),
                style = MaterialTheme.typography.titleMedium,
            )
        }

        if (savingsRate != null) {
            LinearProgressIndicator(
                progress = {
                    savingsRate
                        .movePointLeft(2)
                        .toFloat()
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Text(
            text =
                stringResource(
                    R.string.analytics_savings_rate_description,
                ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
