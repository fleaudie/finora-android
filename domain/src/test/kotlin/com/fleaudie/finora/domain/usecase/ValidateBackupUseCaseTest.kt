package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BackupFormat
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.domain.testing.BackupTestFixtures
import org.junit.Test

class ValidateBackupUseCaseTest {
    private val useCase = ValidateBackupUseCase()
    private val backup = BackupTestFixtures.validBackup()

    @Test
    fun validBackupIsAccepted() {
        useCase(backup)
    }

    @Test
    fun emptyBackupIsAccepted() {
        useCase(BackupTestFixtures.emptyBackup())
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidFormatIsRejected() {
        useCase(
            backup.copy(format = "unknown-backup"),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsupportedFutureVersionIsRejected() {
        useCase(
            backup.copy(
                version = BackupFormat.CURRENT_VERSION + 1,
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun unsupportedOldVersionIsRejected() {
        useCase(
            backup.copy(version = 0),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeCreationTimeIsRejected() {
        useCase(
            backup.copy(createdAt = -1L),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateAccountIdsAreRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            backup.data.accounts +
                                BackupTestFixtures.account,
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateCategoryIdsAreRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        categories =
                            backup.data.categories +
                                BackupTestFixtures.expenseCategory,
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateTransactionIdsAreRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            backup.data.transactions +
                                BackupTestFixtures.expense,
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateBudgetIdsAreRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            backup.data.budgets +
                                BackupTestFixtures.budget,
                    ),
            ),
        )
    }

    @Test
    fun negativeOpeningBalanceIsAccepted() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            listOf(
                                BackupTestFixtures.account.copy(
                                    openingBalance = Money(-5_000L, "TRY"),
                                ),
                                BackupTestFixtures.destinationAccount,
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidAccountCurrencyIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            listOf(
                                BackupTestFixtures.account.copy(
                                    openingBalance = Money(1_000L, "ZZZ"),
                                ),
                                BackupTestFixtures.destinationAccount,
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun overflowingAccountBalanceIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            listOf(
                                BackupTestFixtures.account.copy(openingBalance = Money(Long.MAX_VALUE, "TRY")),
                                BackupTestFixtures.destinationAccount,
                            ),
                        transactions = listOf(BackupTestFixtures.income),
                    ),
            ),
        )
    }
}
