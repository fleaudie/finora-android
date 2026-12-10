package com.fleaudie.finora.feature.analytics.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R

@Composable
internal fun AnalyticsExportResult(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit,
) {
    val titleRes =
        if (isError) {
            R.string.analytics_export_error_title
        } else {
            R.string.analytics_export_success_title
        }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(titleRes),
            )
        },
        text = {
            Text(message)
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(
                        R.string.analytics_export_dismiss,
                    ),
                )
            }
        },
    )
}
