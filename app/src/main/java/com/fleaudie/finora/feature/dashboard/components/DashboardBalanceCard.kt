package com.fleaudie.finora.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CurrencyFinancialSummary
import com.fleaudie.finora.core.model.DashboardSummary

@Composable
internal fun DashboardBalanceCard(
    summary: DashboardSummary,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.account_total_balance),
                style = MaterialTheme.typography.titleMedium,
            )

            summary.currencySummaries.forEachIndexed { index, currency ->
                if (index > 0) {
                    HorizontalDivider(
                        color =
                            MaterialTheme.colorScheme.onPrimary.copy(
                                alpha = 0.25f,
                            ),
                    )
                }

                CurrencyBalance(summary = currency)
            }

            if (summary.accountBalances.any { it.account.isArchived }) {
                Text(
                    text =
                        stringResource(
                            R.string.dashboard_includes_archived,
                        ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun CurrencyBalance(summary: CurrencyFinancialSummary) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = summary.currencyCode,
            style = MaterialTheme.typography.labelLarge,
        )

        Text(
            text = dashboardMoneyText(summary.totalBalance),
            style = MaterialTheme.typography.headlineLarge,
        )
    }
}
