package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R

@Composable
internal fun TransactionsEmptyState(
    hasActiveFilters: Boolean,
    onCreateTransaction: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = Icons.Default.Receipt,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = MaterialTheme.colorScheme.primary,
        )

        Text(
            text =
                stringResource(
                    if (hasActiveFilters) {
                        R.string.transaction_no_results
                    } else {
                        R.string.transaction_empty_title
                    },
                ),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
        )

        Text(
            text =
                stringResource(
                    if (hasActiveFilters) {
                        R.string.transaction_no_results_description
                    } else {
                        R.string.transaction_empty_description
                    },
                ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Button(
            onClick =
                if (hasActiveFilters) {
                    onClearFilters
                } else {
                    onCreateTransaction
                },
        ) {
            Text(
                stringResource(
                    if (hasActiveFilters) {
                        R.string.transaction_clear_filters
                    } else {
                        R.string.add_transaction_title
                    },
                ),
            )
        }
    }
}
