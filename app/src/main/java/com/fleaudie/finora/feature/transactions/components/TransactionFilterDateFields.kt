package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R

@Composable
internal fun TransactionFilterDateFields(
    from: Long?,
    until: Long?,
    onFromChanged: (Long?) -> Unit,
    onUntilChanged: (Long?) -> Unit,
) {
    FilterDateField(
        label = stringResource(R.string.transaction_filter_from),
        timestamp = from,
        onDateChanged = onFromChanged,
    )

    FilterDateField(
        label = stringResource(R.string.transaction_filter_until),
        timestamp = until,
        onDateChanged = onUntilChanged,
    )
}

@Composable
private fun FilterDateField(
    label: String,
    timestamp: Long?,
    onDateChanged: (Long?) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TransactionDateField(
                occurredAt = timestamp ?: System.currentTimeMillis(),
                onDateSelected = onDateChanged,
                enabled = true,
                modifier = Modifier.weight(1f),
                displaySelectedDate = timestamp != null,
            )

            if (timestamp != null) {
                IconButton(
                    onClick = { onDateChanged(null) },
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription =
                            stringResource(
                                R.string.transaction_filter_clear_date,
                            ),
                    )
                }
            }
        }
    }
}
