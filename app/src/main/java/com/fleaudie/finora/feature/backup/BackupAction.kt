package com.fleaudie.finora.feature.backup

sealed interface BackupAction {
    data class CreateBackup(
        val uri: String,
    ) : BackupAction

    data class SelectRestoreFile(
        val uri: String,
    ) : BackupAction

    data object ConfirmRestore : BackupAction

    data object CancelRestore : BackupAction

    data object DismissResult : BackupAction
}
