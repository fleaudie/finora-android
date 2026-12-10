package com.fleaudie.finora.domain.repository

import com.fleaudie.finora.core.model.FinancialBackupData

interface BackupRepository {
    suspend fun createSnapshot(): FinancialBackupData

    suspend fun replaceFinancialData(data: FinancialBackupData)
}
