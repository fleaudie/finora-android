package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.feature.transactions.icon
import com.fleaudie.finora.feature.transactions.labelRes
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.text.DateFormat
import java.util.Date

@Composable
internal fun TransactionCard(
    transaction: Transaction,
    accountName: String,
    categoryName: String?,
    destinationAccountName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TransactionTypeIcon(transaction.type)

            TransactionDetails(
                transaction = transaction,
                accountName = accountName,
                categoryName = categoryName,
                destinationAccountName = destinationAccountName,
                modifier = Modifier.weight(1f),
            )

            TransactionAmount(transaction)
        }
    }
}

@Composable
private fun TransactionTypeIcon(type: TransactionType) {
    val color = transactionColor(type)

    Surface(
        modifier = Modifier.size(44.dp),
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = type.icon,
                contentDescription = null,
                tint = color,
            )
        }
    }
}

@Composable
private fun TransactionDetails(
    transaction: Transaction,
    accountName: String,
    categoryName: String?,
    destinationAccountName: String?,
    modifier: Modifier = Modifier,
) {
    val title =
        if (transaction.type == TransactionType.TRANSFER) {
            stringResource(R.string.transaction_transfer)
        } else {
            categoryName ?: stringResource(transaction.type.labelRes)
        }

    val accountLabel =
        destinationAccountName?.let {
            stringResource(
                R.string.transaction_account_route,
                accountName,
                it,
            )
        } ?: accountName

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = accountLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text =
                DateFormat
                    .getDateInstance(DateFormat.MEDIUM)
                    .format(Date(transaction.occurredAt)),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (transaction.note.isNotBlank()) {
            Text(
                text = transaction.note,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransactionAmount(transaction: Transaction) {
    val amount = MoneyFormatter.format(transaction.amount)

    val formattedAmount =
        when (transaction.type) {
            TransactionType.INCOME -> "+$amount"
            TransactionType.EXPENSE -> "−$amount"
            TransactionType.TRANSFER -> amount
        }

    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = formattedAmount,
            style = MaterialTheme.typography.titleMedium,
            color = transactionColor(transaction.type),
        )

        Text(
            text = stringResource(transaction.type.labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun transactionColor(type: TransactionType) =
    when (type) {
        TransactionType.INCOME -> MaterialTheme.colorScheme.primary
        TransactionType.EXPENSE -> MaterialTheme.colorScheme.error
        TransactionType.TRANSFER -> MaterialTheme.colorScheme.tertiary
    }
