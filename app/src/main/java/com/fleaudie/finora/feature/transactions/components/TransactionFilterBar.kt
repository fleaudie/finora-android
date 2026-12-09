package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R

@Composable
internal fun TransactionFilterBar(
    hasActiveFilters: Boolean,
    resultCount: Int,
    onOpenFilters: () -> Unit,
    onClearFilters: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = hasActiveFilters,
            onClick = onOpenFilters,
            enabled = enabled,
            label = {
                Text(stringResource(R.string.transaction_filters))
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.FilterList,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize),
                )
            },
        )

        Text(
            text =
                pluralStringResource(
                    R.plurals.transaction_result_count,
                    resultCount,
                    resultCount,
                ),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (hasActiveFilters) {
            TextButton(
                onClick = onClearFilters,
                enabled = enabled,
            ) {
                Text(stringResource(R.string.transaction_filter_reset))
            }
        }
    }
}
