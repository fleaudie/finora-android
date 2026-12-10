package com.fleaudie.finora.core.model

data class BackupPreview(
    val backup: FinancialBackup,
) {
    val summary: BackupSummary
        get() = BackupSummary.from(backup)
}
