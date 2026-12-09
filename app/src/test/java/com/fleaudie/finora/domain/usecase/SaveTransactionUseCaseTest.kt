package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.testing.FakeAccountRepository
import com.fleaudie.finora.testing.FakeCategoryRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveTransactionUseCaseTest {
    private val accountRepository = FakeAccountRepository()
    private val categoryRepository = FakeCategoryRepository()
    private val transactionRepository = FakeTransactionRepository()

    private val useCase =
        SaveTransactionUseCase(
            repository = transactionRepository,
            accountRepository = accountRepository,
            categoryRepository = categoryRepository,
        )

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val destination =
        account.copy(
            id = "account-2",
            name = "Savings",
        )

    private val expenseCategory =
        Category(
            id = "expense-category",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val incomeCategory =
        expenseCategory.copy(
            id = "income-category",
            name = "Salary",
            type = CategoryType.INCOME,
        )

    private val expense =
        Transaction(
            id = "transaction-1",
            type = TransactionType.EXPENSE,
            amount = Money(25_000L, "TRY"),
            accountId = account.id,
            categoryId = expenseCategory.id,
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    private val income =
        expense.copy(
            type = TransactionType.INCOME,
            categoryId = incomeCategory.id,
        )

    private val transfer =
        expense.copy(
            type = TransactionType.TRANSFER,
            categoryId = null,
            destinationAccountId = destination.id,
        )

    @Test
    fun `valid expense is saved`() =
        runTest {
            seedData()

            useCase(expense)

            assertEquals(
                expense,
                transactionRepository.getTransaction(expense.id),
            )
        }

    @Test
    fun `valid income is saved`() =
        runTest {
            seedData()

            useCase(income)

            assertEquals(
                income,
                transactionRepository.getTransaction(income.id),
            )
        }

    @Test
    fun `valid transfer is saved`() =
        runTest {
            seedData()

            useCase(transfer)

            assertEquals(
                transfer,
                transactionRepository.getTransaction(transfer.id),
            )
        }

    @Test
    fun `transaction note is trimmed before saving`() =
        runTest {
            seedData()

            useCase(
                expense.copy(note = "  Weekly shopping  "),
            )

            assertEquals(
                "Weekly shopping",
                transactionRepository.getTransaction(expense.id)?.note,
            )
        }

    @Test
    fun `note at maximum length is accepted`() =
        runTest {
            seedData()

            val transaction =
                expense.copy(
                    note =
                        "a".repeat(
                            SaveTransactionUseCase.MAX_NOTE_LENGTH,
                        ),
                )

            useCase(transaction)

            assertEquals(
                transaction,
                transactionRepository.getTransaction(transaction.id),
            )
        }

    @Test
    fun `note exceeding maximum length is rejected`() =
        runTest {
            seedData()

            assertRejected(
                expense.copy(
                    note =
                        "a".repeat(
                            SaveTransactionUseCase.MAX_NOTE_LENGTH + 1,
                        ),
                ),
            )
        }

    @Test
    fun `missing source account is rejected`() =
        runTest {
            seedData()

            assertRejected(
                expense.copy(accountId = "missing-account"),
            )
        }

    @Test
    fun `archived source account is rejected`() =
        runTest {
            seedData()

            accountRepository.saveAccount(
                account.copy(isArchived = true),
            )

            assertRejected(expense)
        }

    @Test
    fun `source account currency mismatch is rejected`() =
        runTest {
            seedData()

            assertRejected(
                expense.copy(amount = Money(25_000L, "USD")),
            )
        }

    @Test
    fun `missing category is rejected`() =
        runTest {
            seedData()

            assertRejected(
                expense.copy(categoryId = "missing-category"),
            )
        }

    @Test
    fun `archived category is rejected`() =
        runTest {
            seedData()

            categoryRepository.saveCategory(
                expenseCategory.copy(isArchived = true),
            )

            assertRejected(expense)
        }

    @Test
    fun `income category cannot be used for expense`() =
        runTest {
            seedData()

            assertRejected(
                expense.copy(categoryId = incomeCategory.id),
            )
        }

    @Test
    fun `expense category cannot be used for income`() =
        runTest {
            seedData()

            assertRejected(
                income.copy(categoryId = expenseCategory.id),
            )
        }

    @Test
    fun `missing destination account is rejected`() =
        runTest {
            seedData()

            assertRejected(
                transfer.copy(
                    destinationAccountId = "missing-account",
                ),
            )
        }

    @Test
    fun `archived destination account is rejected`() =
        runTest {
            seedData()

            accountRepository.saveAccount(
                destination.copy(isArchived = true),
            )

            assertRejected(transfer)
        }

    @Test
    fun `different currency transfer is rejected`() =
        runTest {
            seedData()

            accountRepository.saveAccount(
                destination.copy(
                    openingBalance = Money(100_000L, "USD"),
                ),
            )

            assertRejected(transfer)
        }

    @Test
    fun `invalid currency code is rejected`() =
        runTest {
            seedData()

            accountRepository.saveAccount(
                account.copy(
                    openingBalance = Money(100_000L, "ZZZ"),
                ),
            )

            assertRejected(
                expense.copy(amount = Money(25_000L, "ZZZ")),
            )
        }

    @Test
    fun `updating transaction preserves identity`() =
        runTest {
            seedData()

            useCase(expense)

            val updated =
                expense.copy(
                    amount = Money(50_000L, "TRY"),
                    updatedAt = 3000L,
                )

            useCase(updated)

            assertEquals(
                updated,
                transactionRepository.getTransaction(expense.id),
            )
        }

    private suspend fun seedData() {
        accountRepository.saveAccount(account)
        accountRepository.saveAccount(destination)
        categoryRepository.saveCategory(expenseCategory)
        categoryRepository.saveCategory(incomeCategory)
    }

    private suspend fun assertRejected(transaction: Transaction) {
        val result =
            runCatching {
                useCase(transaction)
            }

        assertTrue(
            result.exceptionOrNull() is IllegalArgumentException,
        )

        assertNull(
            transactionRepository.getTransaction(transaction.id),
        )
    }
}
