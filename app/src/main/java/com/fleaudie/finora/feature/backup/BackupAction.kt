package com.fleaudie.finora.feature.backup

sealed interface BackupAction {
    class CreateBackup(
        val uri: String,
        val password: String,
    ) : BackupAction

    class SelectRestoreFile(
        val uri: String,
        val password: String,
    ) : BackupAction

    data object ConfirmRestore : BackupAction

    data object CancelRestore : BackupAction

    data object DismissResult : BackupAction
}
