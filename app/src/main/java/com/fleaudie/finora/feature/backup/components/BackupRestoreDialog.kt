package com.fleaudie.finora.feature.backup.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.BackupSummary
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
internal fun BackupRestoreDialog(
    summary: BackupSummary,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.backup_restore_title))
        },
        text = {
            BackupPreviewContent(summary)
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = stringResource(R.string.backup_restore),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_cancel))
            }
        },
    )
}

@Composable
private fun BackupPreviewContent(summary: BackupSummary) {
    val formattedDate =
        remember(summary.createdAt) {
            DateTimeFormatter
                .ofLocalizedDateTime(FormatStyle.MEDIUM)
                .withZone(ZoneId.systemDefault())
                .format(Instant.ofEpochMilli(summary.createdAt))
        }

    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text =
                stringResource(
                    R.string.backup_created_at,
                    formattedDate,
                ),
            style = MaterialTheme.typography.bodyMedium,
        )

        BackupSummaryRow(
            label = stringResource(R.string.backup_accounts),
            count = summary.accountCount,
        )

        BackupSummaryRow(
            label = stringResource(R.string.backup_categories),
            count = summary.categoryCount,
        )

        BackupSummaryRow(
            label = stringResource(R.string.backup_transactions),
            count = summary.transactionCount,
        )

        BackupSummaryRow(
            label = stringResource(R.string.backup_budgets),
            count = summary.budgetCount,
        )

        Text(
            text = stringResource(R.string.backup_restore_warning),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = stringResource(R.string.backup_preferences_unchanged),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun BackupSummaryRow(
    label: String,
    count: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
