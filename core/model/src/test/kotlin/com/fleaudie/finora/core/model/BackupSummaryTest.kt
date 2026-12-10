package com.fleaudie.finora.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupSummaryTest {
    @Test
    fun emptyBackupProducesZeroCounts() {
        val backup =
            FinancialBackup(
                format = BackupFormat.IDENTIFIER,
                version = BackupFormat.CURRENT_VERSION,
                createdAt = 1_000L,
                data =
                    FinancialBackupData(
                        accounts = emptyList(),
                        categories = emptyList(),
                        transactions = emptyList(),
                        budgets = emptyList(),
                    ),
            )

        val summary = BackupSummary.from(backup)

        assertEquals(0, summary.accountCount)
        assertEquals(0, summary.categoryCount)
        assertEquals(0, summary.transactionCount)
        assertEquals(0, summary.budgetCount)
    }

    @Test
    fun summaryPreservesBackupCreationTime() {
        val backup =
            FinancialBackup(
                format = BackupFormat.IDENTIFIER,
                version = BackupFormat.CURRENT_VERSION,
                createdAt = 123_456L,
                data =
                    FinancialBackupData(
                        accounts = emptyList(),
                        categories = emptyList(),
                        transactions = emptyList(),
                        budgets = emptyList(),
                    ),
            )

        val summary = BackupSummary.from(backup)

        assertEquals(123_456L, summary.createdAt)
    }
}
