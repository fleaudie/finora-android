package com.fleaudie.finora.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CurrencyFinancialSummary
import com.fleaudie.finora.core.model.Money

@Composable
internal fun DashboardMonthlyCard(
    summary: CurrencyFinancialSummary,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = summary.currencyCode,
                style = MaterialTheme.typography.titleMedium,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FinancialMetric(
                    label = stringResource(R.string.transaction_income),
                    money = summary.monthlyIncome,
                    valueColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )

                FinancialMetric(
                    label = stringResource(R.string.transaction_expense),
                    money = summary.monthlyExpense,
                    valueColor = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
            }

            HorizontalDivider()

            FinancialMetric(
                label = stringResource(R.string.dashboard_net_cash_flow),
                money = summary.netCashFlow,
                valueColor = cashFlowColor(summary.netCashFlow),
            )
        }
    }
}

@Composable
private fun FinancialMetric(
    label: String,
    money: Money?,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text(
            text = dashboardMoneyText(money),
            style = MaterialTheme.typography.titleLarge,
            color =
                if (money == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    valueColor
                },
        )
    }
}

@Composable
private fun cashFlowColor(money: Money?): Color {
    val amount = money?.amountInMinorUnits

    return when {
        amount == null -> MaterialTheme.colorScheme.onSurfaceVariant
        amount > 0L -> MaterialTheme.colorScheme.primary
        amount < 0L -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
}
