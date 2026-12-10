package com.fleaudie.finora.core.model

data class BackupSummary(
    val createdAt: Long,
    val accountCount: Int,
    val categoryCount: Int,
    val transactionCount: Int,
    val budgetCount: Int,
) {
    companion object {
        fun from(backup: FinancialBackup): BackupSummary =
            BackupSummary(
                createdAt = backup.createdAt,
                accountCount = backup.data.accounts.size,
                categoryCount = backup.data.categories.size,
                transactionCount = backup.data.transactions.size,
                budgetCount = backup.data.budgets.size,
            )
    }
}
