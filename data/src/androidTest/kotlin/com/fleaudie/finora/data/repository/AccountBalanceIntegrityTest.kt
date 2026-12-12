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
import com.fleaudie.finora.data.mapper.toDomain
import com.fleaudie.finora.data.mapper.toEntity
import com.fleaudie.finora.domain.usecase.CalculateAccountBalanceUseCase
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountBalanceIntegrityTest {
    private lateinit var database: FinoraDatabase
    private lateinit var accountRepository: AccountRepositoryImpl
    private lateinit var transactionRepository: TransactionRepositoryImpl

    private val calculateAccountBalance = CalculateAccountBalanceUseCase()

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(0L, "TRY"),
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val destination =
        account.copy(
            id = "account-2",
            name = "Savings",
        )

    private val incomeCategory =
        Category(
            id = "category-income",
            name = "Salary",
            type = CategoryType.INCOME,
            icon = CategoryIcon.SALARY,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val expenseCategory =
        Category(
            id = "category-expense",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val income =
        Transaction(
            id = "transaction-income",
            type = TransactionType.INCOME,
            amount = Money(1L, "TRY"),
            accountId = account.id,
            categoryId = incomeCategory.id,
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    private val expense =
        income.copy(
            id = "transaction-expense",
            type = TransactionType.EXPENSE,
            categoryId = expenseCategory.id,
        )

    private val transfer =
        income.copy(
            id = "transaction-transfer",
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

        accountRepository =
            AccountRepositoryImpl(
                accountDao = database.accountDao(),
                transactionDao = database.transactionDao(),
                database = database,
            )

        transactionRepository =
            TransactionRepositoryImpl(
                database = database,
                transactionDao = database.transactionDao(),
            )

        runTest {
            accountRepository.saveAccount(account)
            accountRepository.saveAccount(destination)

            database.categoryDao().upsertCategory(
                incomeCategory.toEntity(),
            )

            database.categoryDao().upsertCategory(
                expenseCategory.toEntity(),
            )
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun newAccountAcceptsMaximumOpeningBalance() =
        runTest {
            val newAccount =
                account.copy(
                    id = "account-max",
                    openingBalance = Money(Long.MAX_VALUE, "TRY"),
                )

            assertNull(accountRepository.getAccount(newAccount.id))

            accountRepository.saveAccount(newAccount)

            assertEquals(
                newAccount,
                accountRepository.getAccount(newAccount.id),
            )

            assertEquals(
                Long.MAX_VALUE,
                getBalance(newAccount.id),
            )
        }

    @Test
    fun newAccountAcceptsMinimumOpeningBalance() =
        runTest {
            val newAccount =
                account.copy(
                    id = "account-min",
                    openingBalance = Money(Long.MIN_VALUE, "TRY"),
                )

            accountRepository.saveAccount(newAccount)

            assertEquals(
                newAccount,
                accountRepository.getAccount(newAccount.id),
            )

            assertEquals(
                Long.MIN_VALUE,
                getBalance(newAccount.id),
            )
        }

    @Test
    fun accountUpdateAcceptsMaximumBalanceWithoutTransactions() =
        runTest {
            saveOpeningBalance(account, Long.MAX_VALUE)

            assertEquals(
                Long.MAX_VALUE,
                getBalance(account.id),
            )
        }

    @Test
    fun accountUpdateAcceptsMinimumBalanceWithoutTransactions() =
        runTest {
            saveOpeningBalance(account, Long.MIN_VALUE)

            assertEquals(
                Long.MIN_VALUE,
                getBalance(account.id),
            )
        }

    @Test
    fun incomeHistoryPreventsPositiveOverflow() =
        runTest {
            transactionRepository.saveTransaction(income)

            assertBalanceUpdateRejected(
                original = account,
                openingBalance = Long.MAX_VALUE,
            )

            assertEquals(
                income,
                transactionRepository.getTransaction(income.id),
            )

            assertEquals(1L, getBalance(account.id))
        }

    @Test
    fun expenseHistoryPreventsNegativeOverflow() =
        runTest {
            transactionRepository.saveTransaction(expense)

            assertBalanceUpdateRejected(
                original = account,
                openingBalance = Long.MIN_VALUE,
            )

            assertEquals(
                expense,
                transactionRepository.getTransaction(expense.id),
            )

            assertEquals(-1L, getBalance(account.id))
        }

    @Test
    fun outgoingTransferPreventsNegativeOverflow() =
        runTest {
            transactionRepository.saveTransaction(transfer)

            assertBalanceUpdateRejected(
                original = account,
                openingBalance = Long.MIN_VALUE,
            )

            assertEquals(
                transfer,
                transactionRepository.getTransaction(transfer.id),
            )

            assertEquals(
                destination,
                accountRepository.getAccount(destination.id),
            )

            assertEquals(-1L, getBalance(account.id))
            assertEquals(1L, getBalance(destination.id))
        }

    @Test
    fun incomingTransferPreventsPositiveOverflow() =
        runTest {
            transactionRepository.saveTransaction(transfer)

            assertBalanceUpdateRejected(
                original = destination,
                openingBalance = Long.MAX_VALUE,
            )

            assertEquals(
                transfer,
                transactionRepository.getTransaction(transfer.id),
            )

            assertEquals(
                account,
                accountRepository.getAccount(account.id),
            )

            assertEquals(-1L, getBalance(account.id))
            assertEquals(1L, getBalance(destination.id))
        }

    @Test
    fun incomeHistoryAllowsExactMaximumBalance() =
        runTest {
            transactionRepository.saveTransaction(income)

            saveOpeningBalance(
                account,
                Long.MAX_VALUE - 1L,
            )

            assertEquals(
                Long.MAX_VALUE,
                getBalance(account.id),
            )
        }

    @Test
    fun expenseHistoryAllowsExactMinimumBalance() =
        runTest {
            transactionRepository.saveTransaction(expense)

            saveOpeningBalance(
                account,
                Long.MIN_VALUE + 1L,
            )

            assertEquals(
                Long.MIN_VALUE,
                getBalance(account.id),
            )
        }

    @Test
    fun incomingTransferAllowsExactMaximumBalance() =
        runTest {
            transactionRepository.saveTransaction(transfer)

            saveOpeningBalance(
                destination,
                Long.MAX_VALUE - 1L,
            )

            assertEquals(
                Long.MAX_VALUE,
                getBalance(destination.id),
            )
        }

    @Test
    fun outgoingTransferAllowsExactMinimumBalance() =
        runTest {
            transactionRepository.saveTransaction(transfer)

            saveOpeningBalance(
                account,
                Long.MIN_VALUE + 1L,
            )

            assertEquals(
                Long.MIN_VALUE,
                getBalance(account.id),
            )
        }

    @Test
    fun offsettingTransactionsAllowMaximumBalance() =
        runTest {
            transactionRepository.saveTransaction(income)
            transactionRepository.saveTransaction(expense)

            saveOpeningBalance(
                account,
                Long.MAX_VALUE,
            )

            assertEquals(
                Long.MAX_VALUE,
                getBalance(account.id),
            )
        }

    @Test
    fun offsettingTransactionsAllowMinimumBalance() =
        runTest {
            transactionRepository.saveTransaction(expense)
            transactionRepository.saveTransaction(income)

            saveOpeningBalance(
                account,
                Long.MIN_VALUE,
            )

            assertEquals(
                Long.MIN_VALUE,
                getBalance(account.id),
            )
        }

    @Test
    fun unrelatedTransactionsDoNotAffectBalanceValidation() =
        runTest {
            transactionRepository.saveTransaction(
                income.copy(accountId = destination.id),
            )

            saveOpeningBalance(
                account,
                Long.MAX_VALUE,
            )

            assertEquals(
                Long.MAX_VALUE,
                getBalance(account.id),
            )

            assertEquals(
                1L,
                getBalance(destination.id),
            )
        }

    @Test
    fun rejectedUpdatePreservesAllAccountFields() =
        runTest {
            transactionRepository.saveTransaction(income)

            val updated =
                account.copy(
                    name = "Rejected Account Name",
                    openingBalance = Money(Long.MAX_VALUE, "TRY"),
                    updatedAt = 5000L,
                )

            val result =
                runCatching {
                    accountRepository.saveAccount(updated)
                }

            assertTrue(
                result.exceptionOrNull() is ArithmeticException,
            )

            assertEquals(
                account,
                accountRepository.getAccount(account.id),
            )

            assertEquals(
                income,
                transactionRepository.getTransaction(income.id),
            )
        }

    @Test
    fun validUpdateSucceedsAfterRejectedUpdate() =
        runTest {
            transactionRepository.saveTransaction(income)

            assertBalanceUpdateRejected(
                original = account,
                openingBalance = Long.MAX_VALUE,
            )

            saveOpeningBalance(
                account,
                100L,
            )

            assertEquals(
                101L,
                getBalance(account.id),
            )
        }

    @Test
    fun accountNameCanChangeAtMaximumBalance() =
        runTest {
            transactionRepository.saveTransaction(income)

            saveOpeningBalance(
                account,
                Long.MAX_VALUE - 1L,
            )

            val saved =
                requireNotNull(
                    accountRepository.getAccount(account.id),
                )

            val updated =
                saved.copy(
                    name = "Updated Account",
                    updatedAt = 5000L,
                )

            accountRepository.saveAccount(updated)

            assertEquals(
                updated,
                accountRepository.getAccount(account.id),
            )

            assertEquals(
                Long.MAX_VALUE,
                getBalance(account.id),
            )
        }

    private suspend fun saveOpeningBalance(
        original: Account,
        openingBalance: Long,
    ) {
        val updated =
            original.copy(
                openingBalance = Money(openingBalance, "TRY"),
                updatedAt = 3000L,
            )

        accountRepository.saveAccount(updated)

        assertEquals(
            updated,
            accountRepository.getAccount(original.id),
        )
    }

    private suspend fun assertBalanceUpdateRejected(
        original: Account,
        openingBalance: Long,
    ) {
        val updated =
            original.copy(
                openingBalance = Money(openingBalance, "TRY"),
                updatedAt = 3000L,
            )

        val result =
            runCatching {
                accountRepository.saveAccount(updated)
            }

        assertTrue(
            result.exceptionOrNull() is ArithmeticException,
        )

        assertEquals(
            original,
            accountRepository.getAccount(original.id),
        )
    }

    private suspend fun getBalance(accountId: String): Long {
        val savedAccount =
            requireNotNull(
                accountRepository.getAccount(accountId),
            )

        val transactions =
            database
                .transactionDao()
                .getTransactionsByAccount(accountId)
                .map { it.toDomain() }

        return calculateAccountBalance(
            savedAccount,
            transactions,
        ).amountInMinorUnits
    }
}
