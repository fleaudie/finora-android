package com.fleaudie.finora.feature.accounts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.AccountBalance
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.math.BigInteger

@Composable
internal fun AccountBalanceCard(
    accountBalances: List<AccountBalance>,
    modifier: Modifier = Modifier,
) {
    val activeBalances =
        accountBalances.filterNot { it.account.isArchived }

    val totals =
        activeBalances
            .groupBy { it.account.openingBalance.currencyCode }
            .toSortedMap()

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
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.account_total_balance),
                style = MaterialTheme.typography.bodyMedium,
            )

            if (totals.isEmpty()) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.headlineLarge,
                )
            }

            totals.forEach { (currency, items) ->
                CurrencyTotal(
                    currency = currency,
                    accountBalances = items,
                )
            }

            val count = activeBalances.size

            Text(
                text =
                    pluralStringResource(
                        R.plurals.account_active_count,
                        count,
                        count,
                    ),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun CurrencyTotal(
    currency: String,
    accountBalances: List<AccountBalance>,
) {
    val total = calculateCurrencyTotal(accountBalances)

    val formatted =
        if (total != null) {
            MoneyFormatter.format(Money(total, currency))
        } else {
            "$currency · ${stringResource(R.string.account_balance_unavailable)}"
        }

    Text(
        text = formatted,
        style = MaterialTheme.typography.headlineLarge,
    )
}

private fun calculateCurrencyTotal(accountBalances: List<AccountBalance>): Long? {
    if (accountBalances.any { it.currentBalance == null }) {
        return null
    }

    return try {
        accountBalances
            .fold(BigInteger.ZERO) { sum, item ->
                sum.add(
                    BigInteger.valueOf(
                        requireNotNull(item.currentBalance).amountInMinorUnits,
                    ),
                )
            }.longValueExact()
    } catch (_: ArithmeticException) {
        null
    }
}
