package com.fleaudie.finora.feature.budget.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R

@Composable
internal fun DeleteBudgetDialog(
    categoryName: String,
    isDeleting: Boolean,
    hasError: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            if (!isDeleting) {
                onDismiss()
            }
        },
        title = {
            Text(stringResource(R.string.budget_delete))
        },
        text = {
            DeleteBudgetDialogContent(
                categoryName = categoryName,
                hasError = hasError,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isDeleting,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
            ) {
                Text(
                    stringResource(
                        if (isDeleting) {
                            R.string.budget_deleting
                        } else {
                            R.string.budget_delete
                        },
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isDeleting,
            ) {
                Text(stringResource(R.string.budget_cancel))
            }
        },
    )
}

@Composable
private fun DeleteBudgetDialogContent(
    categoryName: String,
    hasError: Boolean,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            stringResource(
                R.string.budget_delete_message,
                categoryName,
            ),
        )

        if (hasError) {
            Text(
                text =
                    stringResource(
                        R.string.budget_operation_error,
                    ),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}
