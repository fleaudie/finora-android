package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.domain.testing.BackupTestFixtures
import org.junit.Test

class ValidateBackupRelationshipsTest {
    private val useCase = ValidateBackupUseCase()
    private val backup = BackupTestFixtures.validBackup()

    @Test(expected = IllegalArgumentException::class)
    fun missingTransactionAccountIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.expense.copy(
                                    accountId = "missing-account",
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingTransactionCategoryIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.expense.copy(
                                    categoryId = "missing-category",
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingTransferDestinationIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.transfer.copy(
                                    destinationAccountId = "missing-account",
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun transactionCurrencyMismatchIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.expense.copy(
                                    amount = Money(2_500L, "USD"),
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun transferDestinationCurrencyMismatchIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            listOf(
                                BackupTestFixtures.account,
                                BackupTestFixtures.destinationAccount.copy(
                                    openingBalance = Money(10_000L, "USD"),
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun expenseWithIncomeCategoryIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.expense.copy(
                                    categoryId =
                                        BackupTestFixtures.incomeCategory.id,
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun incomeWithExpenseCategoryIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.income.copy(
                                    categoryId =
                                        BackupTestFixtures.expenseCategory.id,
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun excessiveTransactionNoteIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.expense.copy(
                                    note =
                                        "a".repeat(
                                            SaveTransactionUseCase.MAX_NOTE_LENGTH + 1,
                                        ),
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test
    fun maximumLengthTransactionNoteIsAccepted() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        transactions =
                            listOf(
                                BackupTestFixtures.expense.copy(
                                    note =
                                        "a".repeat(
                                            SaveTransactionUseCase.MAX_NOTE_LENGTH,
                                        ),
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun blankBudgetIdIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            listOf(
                                BackupTestFixtures.budget.copy(id = ""),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroBudgetAmountIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            listOf(
                                BackupTestFixtures.budget.copy(
                                    amount = Money(0L, "TRY"),
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeBudgetAmountIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            listOf(
                                BackupTestFixtures.budget.copy(
                                    amount = Money(-1L, "TRY"),
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun missingBudgetCategoryIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            listOf(
                                BackupTestFixtures.budget.copy(
                                    categoryId = "missing-category",
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun budgetWithIncomeCategoryIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            listOf(
                                BackupTestFixtures.budget.copy(
                                    categoryId =
                                        BackupTestFixtures.incomeCategory.id,
                                ),
                            ),
                    ),
            ),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateBudgetCombinationIsRejected() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            backup.data.budgets +
                                BackupTestFixtures.budget.copy(
                                    id = "budget-2",
                                ),
                    ),
            ),
        )
    }

    @Test
    fun budgetsWithDifferentCurrenciesAreAccepted() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            backup.data.budgets +
                                BackupTestFixtures.budget.copy(
                                    id = "budget-2",
                                    amount = Money(5_000L, "USD"),
                                ),
                    ),
            ),
        )
    }

    @Test
    fun budgetsWithDifferentMonthsAreAccepted() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        budgets =
                            backup.data.budgets +
                                BackupTestFixtures.budget.copy(
                                    id = "budget-2",
                                    month =
                                        BackupTestFixtures.budget.month.plusMonths(1),
                                ),
                    ),
            ),
        )
    }

    @Test
    fun archivedAccountsAndCategoriesAreAccepted() {
        useCase(
            backup.copy(
                data =
                    backup.data.copy(
                        accounts =
                            backup.data.accounts.map {
                                it.copy(isArchived = true)
                            },
                        categories =
                            backup.data.categories.map {
                                it.copy(isArchived = true)
                            },
                    ),
            ),
        )
    }
}
