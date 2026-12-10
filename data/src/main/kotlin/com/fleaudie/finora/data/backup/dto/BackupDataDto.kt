package com.fleaudie.finora.data.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BackupDataDto(
    val accounts: List<BackupAccountDto>,
    val categories: List<BackupCategoryDto>,
    val transactions: List<BackupTransactionDto>,
    val budgets: List<BackupBudgetDto>,
)
