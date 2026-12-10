package com.fleaudie.finora.feature.backup.components

import androidx.compose.runtime.Composable
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.backup.BackupAction
import com.fleaudie.finora.feature.backup.BackupUiState
import com.fleaudie.finora.feature.backup.toMessageRes

@Composable
internal fun BackupDialogs(
    state: BackupUiState,
    onAction: (BackupAction) -> Unit,
) {
    val onDismiss = {
        onAction(BackupAction.DismissResult)
    }

    when (state) {
        is BackupUiState.RestorePreview ->
            BackupRestoreDialog(
                summary = state.summary,
                onConfirm = {
                    onAction(BackupAction.ConfirmRestore)
                },
                onDismiss = {
                    onAction(BackupAction.CancelRestore)
                },
            )

        BackupUiState.BackupCreated ->
            BackupResultDialog(
                titleRes = R.string.backup_created_title,
                messageRes = R.string.backup_created_message,
                onDismiss = onDismiss,
            )

        BackupUiState.BackupRestored ->
            BackupResultDialog(
                titleRes = R.string.backup_restored_title,
                messageRes = R.string.backup_restored_message,
                onDismiss = onDismiss,
            )

        is BackupUiState.Error ->
            BackupResultDialog(
                titleRes = R.string.backup_error_title,
                messageRes = state.error.toMessageRes(),
                onDismiss = onDismiss,
            )

        BackupUiState.Idle,
        is BackupUiState.Loading,
        -> Unit
    }
}
