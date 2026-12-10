package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BackupFormat
import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.domain.repository.BackupCodec
import com.fleaudie.finora.domain.repository.BackupRepository

class CreateBackupUseCase(
    private val repository: BackupRepository,
    private val codec: BackupCodec,
    private val validateBackup: ValidateBackupUseCase,
) {
    suspend operator fun invoke(createdAt: Long): String {
        val backup =
            FinancialBackup(
                format = BackupFormat.IDENTIFIER,
                version = BackupFormat.CURRENT_VERSION,
                createdAt = createdAt,
                data = repository.createSnapshot(),
            )

        validateBackup(backup)

        return codec.encode(backup)
    }
}
