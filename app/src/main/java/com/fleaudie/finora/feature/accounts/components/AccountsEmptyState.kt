package com.fleaudie.finora.feature.accounts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Add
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
internal fun AccountsEmptyState(
    showArchived: Boolean,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = Icons.Default.AccountBox,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )

        Text(
            text =
                stringResource(
                    if (showArchived) {
                        R.string.account_archived_empty_title
                    } else {
                        R.string.account_empty_title
                    },
                ),
            style = MaterialTheme.typography.titleLarge,
        )

        Text(
            text =
                stringResource(
                    if (showArchived) {
                        R.string.account_archived_empty_description
                    } else {
                        R.string.account_empty_description
                    },
                ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        if (!showArchived) {
            Button(onClick = onCreateAccount) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                )

                Text(
                    text = stringResource(R.string.account_create),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}
