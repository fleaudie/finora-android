package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.BackupFormat
import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.core.model.Money

internal object BackupViewModelTestFixtures {
    const val TIMESTAMP = 1_797_000_000_000L

    fun emptySnapshot(): FinancialBackupData =
        FinancialBackupData(
            accounts = emptyList(),
            categories = emptyList(),
            transactions = emptyList(),
            budgets = emptyList(),
        )

    fun populatedSnapshot(): FinancialBackupData =
        emptySnapshot().copy(
            accounts =
                listOf(
                    Account(
                        id = "account-1",
                        name = "Cash",
                        type = AccountType.CASH,
                        openingBalance = Money(100_000L, "TRY"),
                        createdAt = TIMESTAMP,
                        updatedAt = TIMESTAMP,
                    ),
                ),
        )

    fun validBackup(): FinancialBackup =
        FinancialBackup(
            format = BackupFormat.IDENTIFIER,
            version = BackupFormat.CURRENT_VERSION,
            createdAt = TIMESTAMP,
            data = populatedSnapshot(),
        )
}
