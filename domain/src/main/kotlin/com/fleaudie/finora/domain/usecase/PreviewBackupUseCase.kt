package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BackupPreview
import com.fleaudie.finora.domain.repository.BackupCodec

class PreviewBackupUseCase(
    private val codec: BackupCodec,
    private val validateBackup: ValidateBackupUseCase,
) {
    operator fun invoke(content: String): BackupPreview {
        val backup = codec.decode(content)

        validateBackup(backup)

        return BackupPreview(backup)
    }
}
