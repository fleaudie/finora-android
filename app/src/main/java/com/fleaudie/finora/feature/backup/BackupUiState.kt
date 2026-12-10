package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.core.model.BackupSummary

sealed interface BackupUiState {
    data object Idle : BackupUiState

    data class Loading(
        val operation: BackupOperation,
    ) : BackupUiState

    data class RestorePreview(
        val summary: BackupSummary,
    ) : BackupUiState

    data object BackupCreated : BackupUiState

    data object BackupRestored : BackupUiState

    data class Error(
        val error: BackupError,
    ) : BackupUiState
}
