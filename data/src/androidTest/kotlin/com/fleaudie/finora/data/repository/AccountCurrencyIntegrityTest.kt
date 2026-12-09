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
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountCurrencyIntegrityTest {
    private lateinit var database: FinoraDatabase
    private lateinit var accountRepository: AccountRepositoryImpl
    private lateinit var transactionRepository: TransactionRepositoryImpl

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
            database.categoryDao().upsertCategory(category.toEntity())
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun currencyCanChangeWithoutTransactionHistory() =
        runTest {
            val updated =
                account.copy(
                    openingBalance = Money(100_000L, "USD"),
                    updatedAt = 3000L,
                )

            accountRepository.saveAccount(updated)

            assertEquals(
                updated,
                accountRepository.getAccount(account.id),
            )
        }

    @Test
    fun expenseHistoryPreventsCurrencyChange() =
        runTest {
            transactionRepository.saveTransaction(expense)

            assertCurrencyChangeRejected(account)

            assertEquals(
                expense,
                transactionRepository.getTransaction(expense.id),
            )
        }

    @Test
    fun outgoingTransferPreventsCurrencyChange() =
        runTest {
            transactionRepository.saveTransaction(transfer)

            assertCurrencyChangeRejected(account)
        }

    @Test
    fun incomingTransferPreventsCurrencyChange() =
        runTest {
            transactionRepository.saveTransaction(transfer)

            assertCurrencyChangeRejected(destination)
        }

    @Test
    fun accountNameCanChangeWithTransactionHistory() =
        runTest {
            transactionRepository.saveTransaction(expense)

            val updated =
                account.copy(
                    name = "Updated Account",
                    updatedAt = 3000L,
                )

            accountRepository.saveAccount(updated)

            assertEquals(
                updated,
                accountRepository.getAccount(account.id),
            )
        }

    @Test
    fun openingBalanceCanChangeWithoutChangingCurrency() =
        runTest {
            transactionRepository.saveTransaction(expense)

            val updated =
                account.copy(
                    openingBalance = Money(200_000L, "TRY"),
                    updatedAt = 3000L,
                )

            accountRepository.saveAccount(updated)

            assertEquals(
                updated,
                accountRepository.getAccount(account.id),
            )
        }

    @Test
    fun currencyCanChangeAfterAllTransactionsAreDeleted() =
        runTest {
            transactionRepository.saveTransaction(expense)
            transactionRepository.deleteTransaction(expense.id)

            val updated =
                account.copy(
                    openingBalance = Money(100_000L, "USD"),
                    updatedAt = 3000L,
                )

            accountRepository.saveAccount(updated)

            assertEquals(
                updated,
                accountRepository.getAccount(account.id),
            )
        }

    private suspend fun assertCurrencyChangeRejected(original: Account) {
        val updated =
            original.copy(
                openingBalance = Money(100_000L, "USD"),
                updatedAt = 3000L,
            )

        val result =
            runCatching {
                accountRepository.saveAccount(updated)
            }

        assertTrue(
            result.exceptionOrNull() is IllegalArgumentException,
        )

        assertEquals(
            original,
            accountRepository.getAccount(original.id),
        )
    }
}
