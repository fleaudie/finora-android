package com.fleaudie.finora.data.local.dao

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.entity.AccountEntity
import com.fleaudie.finora.data.local.entity.CategoryEntity
import com.fleaudie.finora.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {
    private lateinit var database: FinoraDatabase
    private lateinit var transactionDao: TransactionDao

    private val account =
        AccountEntity(
            id = "account-1",
            name = "Main Account",
            type = "BANK_ACCOUNT",
            openingBalanceMinorUnits = 100_000L,
            currencyCode = "TRY",
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val destinationAccount =
        account.copy(
            id = "account-2",
            name = "Cash Account",
            type = "CASH",
        )

    private val category =
        CategoryEntity(
            id = "category-1",
            name = "Salary",
            type = "INCOME",
            icon = "salary",
            color = "#4CAF50",
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val income =
        TransactionEntity(
            id = "transaction-1",
            type = "INCOME",
            amountMinorUnits = 50_000L,
            currencyCode = "TRY",
            accountId = account.id,
            categoryId = category.id,
            destinationAccountId = null,
            note = "Monthly salary",
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    private val transfer =
        income.copy(
            id = "transaction-2",
            type = "TRANSFER",
            categoryId = null,
            destinationAccountId = destinationAccount.id,
            note = "",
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

        transactionDao = database.transactionDao()

        runTest {
            database.accountDao().upsertAccount(account)
            database.accountDao().upsertAccount(destinationAccount)
            database.categoryDao().upsertCategory(category)
        }
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertTransactionAndRetrieveById() =
        runTest {
            transactionDao.upsertTransaction(income)

            assertEquals(
                income,
                transactionDao.getTransaction(income.id),
            )
        }

    @Test
    fun updateTransactionWithoutCreatingDuplicate() =
        runTest {
            transactionDao.upsertTransaction(income)

            val updatedTransaction =
                income.copy(
                    amountMinorUnits = 75_000L,
                    note = "Updated salary",
                    updatedAt = 3000L,
                )

            transactionDao.upsertTransaction(updatedTransaction)

            val transactions =
                transactionDao.observeTransactions().first()

            assertEquals(1, transactions.size)
            assertEquals(updatedTransaction, transactions.single())
        }

    @Test
    fun observeTransactionById() =
        runTest {
            transactionDao.upsertTransaction(income)

            assertEquals(
                income,
                transactionDao.observeTransaction(income.id).first(),
            )
        }

    @Test
    fun returnNullForMissingTransaction() =
        runTest {
            assertNull(
                transactionDao.getTransaction("missing"),
            )
        }

    @Test
    fun observeTransactionsInDescendingDateOrder() =
        runTest {
            val newerTransaction =
                income.copy(
                    id = "transaction-3",
                    occurredAt = 5000L,
                )

            transactionDao.upsertTransaction(income)
            transactionDao.upsertTransaction(newerTransaction)

            assertEquals(
                listOf(newerTransaction, income),
                transactionDao.observeTransactions().first(),
            )
        }

    @Test
    fun observeTransactionsForSourceAccount() =
        runTest {
            transactionDao.upsertTransaction(income)
            transactionDao.upsertTransaction(transfer)

            val transactions =
                transactionDao
                    .observeTransactionsByAccount(account.id)
                    .first()

            assertEquals(
                setOf(income, transfer),
                transactions.toSet(),
            )
        }

    @Test
    fun observeIncomingTransferForDestinationAccount() =
        runTest {
            transactionDao.upsertTransaction(income)
            transactionDao.upsertTransaction(transfer)

            val transactions =
                transactionDao
                    .observeTransactionsByAccount(destinationAccount.id)
                    .first()

            assertEquals(listOf(transfer), transactions)
        }

    @Test
    fun deleteTransaction() =
        runTest {
            transactionDao.upsertTransaction(income)
            transactionDao.deleteTransaction(income.id)

            assertNull(transactionDao.getTransaction(income.id))
            assertTrue(transactionDao.observeTransactions().first().isEmpty())
        }

    @Test
    fun detectTransactionsForBothTransferAccounts() =
        runTest {
            assertFalse(
                transactionDao.hasTransactionsForAccount(account.id),
            )

            transactionDao.upsertTransaction(transfer)

            assertTrue(
                transactionDao.hasTransactionsForAccount(account.id),
            )

            assertTrue(
                transactionDao.hasTransactionsForAccount(destinationAccount.id),
            )
        }

    @Test
    fun rejectTransactionWithMissingAccount() =
        runTest {
            assertForeignKeyViolation(
                income.copy(accountId = "missing-account"),
            )
        }

    @Test
    fun rejectTransactionWithMissingCategory() =
        runTest {
            assertForeignKeyViolation(
                income.copy(categoryId = "missing-category"),
            )
        }

    @Test
    fun rejectTransferWithMissingDestinationAccount() =
        runTest {
            assertForeignKeyViolation(
                transfer.copy(destinationAccountId = "missing-account"),
            )
        }

    private suspend fun assertForeignKeyViolation(transaction: TransactionEntity) {
        try {
            transactionDao.upsertTransaction(transaction)
            fail("Expected foreign key constraint violation.")
        } catch (_: SQLiteConstraintException) {
            assertNull(transactionDao.getTransaction(transaction.id))
        }
    }
}
