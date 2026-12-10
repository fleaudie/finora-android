package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BackupPreview
import com.fleaudie.finora.domain.repository.BackupRepository

class RestoreBackupUseCase(
    private val repository: BackupRepository,
    private val validateBackup: ValidateBackupUseCase,
) {
    suspend operator fun invoke(preview: BackupPreview) {
        validateBackup(preview.backup)

        repository.replaceFinancialData(preview.backup.data)
    }
}
