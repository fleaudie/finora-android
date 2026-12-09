package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.feature.transactions.labelRes
import com.fleaudie.finora.ui.util.MoneyFormatter

@Composable
internal fun DeleteTransactionDialog(
    transaction: Transaction,
    isDeleting: Boolean,
    hasError: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            if (!isDeleting) onDismiss()
        },
        icon = {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(stringResource(R.string.transaction_delete_title))
        },
        text = {
            DeleteTransactionContent(
                transaction = transaction,
                hasError = hasError,
            )
        },
        confirmButton = {
            DeleteTransactionConfirmButton(
                isDeleting = isDeleting,
                onConfirm = onConfirm,
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isDeleting,
            ) {
                Text(stringResource(R.string.account_cancel))
            }
        },
    )
}

@Composable
private fun DeleteTransactionContent(
    transaction: Transaction,
    hasError: Boolean,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            stringResource(
                R.string.transaction_delete_description,
            ),
        )

        Text(
            text =
                stringResource(
                    R.string.transaction_delete_summary,
                    stringResource(transaction.type.labelRes),
                    MoneyFormatter.format(transaction.amount),
                ),
            style = MaterialTheme.typography.titleMedium,
        )

        if (hasError) {
            Text(
                text =
                    stringResource(
                        R.string.transaction_operation_error,
                    ),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun DeleteTransactionConfirmButton(
    isDeleting: Boolean,
    onConfirm: () -> Unit,
) {
    TextButton(
        onClick = onConfirm,
        enabled = !isDeleting,
    ) {
        if (isDeleting) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = stringResource(R.string.transaction_delete_action),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
