package com.fleaudie.finora.domain.testing

import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.domain.repository.BackupRepository

internal class FakeBackupRepository(
    var snapshot: FinancialBackupData,
) : BackupRepository {
    var snapshotCalls = 0
        private set

    var restoreCalls = 0
        private set

    var snapshotFailure: Exception? = null
    var restoreFailure: Exception? = null

    override suspend fun createSnapshot(): FinancialBackupData {
        snapshotCalls++

        snapshotFailure?.let { throw it }

        return snapshot
    }

    override suspend fun replaceFinancialData(data: FinancialBackupData) {
        restoreCalls++

        restoreFailure?.let { throw it }

        snapshot = data
    }
}
