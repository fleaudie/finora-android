package com.fleaudie.finora.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.mapper.toEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionRepositoryIntegrationTest {
    private lateinit var database: FinoraDatabase
    private lateinit var repository: TransactionRepositoryImpl
    private lateinit var accountRepository: AccountRepositoryImpl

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

    private val category =
        Category(
            id = "category-1",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val expense =
        Transaction(
            id = "transaction-1",
            type = TransactionType.EXPENSE,
            amount = Money(25_000L, "TRY"),
            accountId = account.id,
            categoryId = category.id,
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    private val transfer =
        expense.copy(
            id = "transaction-2",
            type = TransactionType.TRANSFER,
            categoryId = null,
            destinationAccountId = destination.id,
        )

    @Before
    fun setUp() {
        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        database =
            Room
                .inMemoryDatabaseBuilder(
                    context,
                    FinoraDatabase::class.java,
                ).build()

        repository =
            TransactionRepositoryImpl(
                database = database,
                transactionDao = database.transactionDao(),
            )

        accountRepository =
            AccountRepositoryImpl(
                accountDao = database.accountDao(),
                transactionDao = database.transactionDao(),
                database = database,
            )

        runTest {
            accountRepository.saveAccount(account)
            accountRepository.saveAccount(destination)
            database.categoryDao().upsertCategory(category.toEntity())
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun validTransactionIsPersisted() =
        runTest {
            repository.saveTransaction(expense)

            assertEquals(
                expense,
                repository.getTransaction(expense.id),
            )
        }

    @Test
    fun transferIsVisibleFromBothAccounts() =
        runTest {
            repository.saveTransaction(transfer)

            assertEquals(
                listOf(transfer),
                repository
                    .observeTransactionsByAccount(account.id)
                    .first(),
            )

            assertEquals(
                listOf(transfer),
                repository
                    .observeTransactionsByAccount(destination.id)
                    .first(),
            )

            assertEquals(
                1,
                repository.observeTransactions().first().size,
            )
        }

    @Test
    fun missingAccountPreventsPersistence() =
        runTest {
            assertRejected(
                expense.copy(accountId = "missing-account"),
            )

            assertNull(repository.getTransaction(expense.id))
        }

    @Test
    fun archivedAccountPreventsPersistence() =
        runTest {
            accountRepository.archiveAccount(
                id = account.id,
                updatedAt = 3000L,
            )

            assertRejected(expense)

            assertNull(repository.getTransaction(expense.id))
        }

    @Test
    fun archivedCategoryPreventsPersistence() =
        runTest {
            database.categoryDao().upsertCategory(
                category.copy(isArchived = true).toEntity(),
            )

            assertRejected(expense)

            assertNull(repository.getTransaction(expense.id))
        }

    @Test
    fun categoryTypeMismatchPreventsPersistence() =
        runTest {
            assertRejected(
                expense.copy(type = TransactionType.INCOME),
            )

            assertNull(repository.getTransaction(expense.id))
        }

    @Test
    fun currencyMismatchPreventsPersistence() =
        runTest {
            assertRejected(
                expense.copy(amount = Money(25_000L, "USD")),
            )

            assertNull(repository.getTransaction(expense.id))
        }

    @Test
    fun crossCurrencyTransferPreventsPersistence() =
        runTest {
            accountRepository.saveAccount(
                destination.copy(
                    openingBalance = Money(100_000L, "USD"),
                ),
            )

            assertRejected(transfer)

            assertNull(repository.getTransaction(transfer.id))
        }

    @Test
    fun rejectedUpdatePreservesOriginalTransaction() =
        runTest {
            repository.saveTransaction(expense)

            assertRejected(
                expense.copy(
                    amount = Money(50_000L, "USD"),
                    updatedAt = 3000L,
                ),
            )

            assertEquals(
                expense,
                repository.getTransaction(expense.id),
            )
        }

    @Test
    fun validUpdateDoesNotCreateDuplicateTransaction() =
        runTest {
            repository.saveTransaction(expense)

            val updated =
                expense.copy(
                    amount = Money(50_000L, "TRY"),
                    updatedAt = 3000L,
                )

            repository.saveTransaction(updated)

            assertEquals(
                listOf(updated),
                repository.observeTransactions().first(),
            )
        }

    @Test
    fun deletingTransferRemovesItFromBothAccounts() =
        runTest {
            repository.saveTransaction(transfer)

            repository.deleteTransaction(transfer.id)

            assertTrue(
                repository
                    .observeTransactionsByAccount(account.id)
                    .first()
                    .isEmpty(),
            )

            assertTrue(
                repository
                    .observeTransactionsByAccount(destination.id)
                    .first()
                    .isEmpty(),
            )
        }

    @Test
    fun archivedAccountHistoryRemainsAccessible() =
        runTest {
            repository.saveTransaction(expense)

            accountRepository.archiveAccount(
                id = account.id,
                updatedAt = 3000L,
            )

            assertEquals(
                expense,
                repository.getTransaction(expense.id),
            )
        }

    @Test
    fun transferOverflowRollsBackBothAccounts() =
        runTest {
            accountRepository.saveAccount(destination.copy(openingBalance = Money(Long.MAX_VALUE, "TRY")))
            val result = runCatching { repository.saveTransaction(transfer) }
            assertTrue(result.exceptionOrNull() is ArithmeticException)
            assertNull(repository.getTransaction(transfer.id))
        }

    @Test
    fun deletingExpenseCannotOverflowBalance() =
        runTest {
            accountRepository.saveAccount(account.copy(openingBalance = Money(Long.MAX_VALUE, "TRY")))
            repository.saveTransaction(expense)
            database.categoryDao().upsertCategory(
                category.copy(id = "income", type = CategoryType.INCOME).toEntity(),
            )
            val income = expense.copy(id = "income", type = TransactionType.INCOME, categoryId = "income")
            repository.saveTransaction(income)
            val result = runCatching { repository.deleteTransaction(expense.id) }
            assertTrue(result.exceptionOrNull() is ArithmeticException)
            assertEquals(expense, repository.getTransaction(expense.id))
        }

    @Test
    fun movingExpenseCannotOverflowOriginalAccount() =
        runTest {
            accountRepository.saveAccount(account.copy(openingBalance = Money(Long.MAX_VALUE, "TRY")))
            repository.saveTransaction(expense)
            database.categoryDao().upsertCategory(
                category.copy(id = "income", type = CategoryType.INCOME).toEntity(),
            )
            repository.saveTransaction(
                expense.copy(id = "income", type = TransactionType.INCOME, categoryId = "income"),
            )
            val result = runCatching { repository.saveTransaction(expense.copy(accountId = destination.id)) }
            assertTrue(result.exceptionOrNull() is ArithmeticException)
            assertEquals(expense, repository.getTransaction(expense.id))
        }

    private suspend fun assertRejected(transaction: Transaction) {
        val result =
            runCatching {
                repository.saveTransaction(transaction)
            }

        assertTrue(
            result.exceptionOrNull() is IllegalArgumentException,
        )
    }
}
