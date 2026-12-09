package com.fleaudie.finora.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.AccountBalance
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun DashboardTransactionCard(
    transaction: Transaction,
    accountBalances: List<AccountBalance>,
    zoneId: ZoneId,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = transactionTypeLabel(transaction.type),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )

                Text(
                    text = signedTransactionAmount(transaction),
                    style = MaterialTheme.typography.titleMedium,
                    color = transactionColor(transaction.type),
                )
            }

            Text(
                text = transactionAccountLabel(transaction, accountBalances),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (transaction.note.isNotBlank()) {
                Text(
                    text = transaction.note,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Text(
                text = transactionDate(transaction, zoneId),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun transactionTypeLabel(type: TransactionType): String =
    stringResource(
        when (type) {
            TransactionType.INCOME -> R.string.transaction_income
            TransactionType.EXPENSE -> R.string.transaction_expense
            TransactionType.TRANSFER -> R.string.transaction_transfer
        },
    )

@Composable
private fun transactionColor(type: TransactionType): Color =
    when (type) {
        TransactionType.INCOME -> MaterialTheme.colorScheme.primary
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.onSurface
    }

private fun signedTransactionAmount(transaction: Transaction): String {
    val formatted = MoneyFormatter.format(transaction.amount)

    return when (transaction.type) {
        TransactionType.INCOME -> "+$formatted"
        TransactionType.EXPENSE -> "−$formatted"
        TransactionType.TRANSFER -> formatted
    }
}

@Composable
private fun transactionAccountLabel(
    transaction: Transaction,
    accountBalances: List<AccountBalance>,
): String {
    val unknownAccount =
        stringResource(R.string.transaction_unknown_account)

    val sourceName =
        accountBalances
            .find { it.account.id == transaction.accountId }
            ?.account
            ?.name ?: unknownAccount

    return if (transaction.type == TransactionType.TRANSFER) {
        val destinationName =
            accountBalances
                .find {
                    it.account.id == transaction.destinationAccountId
                }?.account
                ?.name ?: unknownAccount

        stringResource(
            R.string.transaction_account_route,
            sourceName,
            destinationName,
        )
    } else {
        sourceName
    }
}

private fun transactionDate(
    transaction: Transaction,
    zoneId: ZoneId,
): String =
    Instant
        .ofEpochMilli(transaction.occurredAt)
        .atZone(zoneId)
        .format(
            DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM),
        )
