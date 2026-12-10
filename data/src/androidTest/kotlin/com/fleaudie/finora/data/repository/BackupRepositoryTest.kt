package com.fleaudie.finora.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.mapper.toEntity
import com.fleaudie.finora.data.testing.BackupIntegrationFixtures
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupRepositoryTest {
    private lateinit var database: FinoraDatabase
    private lateinit var repository: BackupRepositoryImpl

    private val snapshot =
        BackupIntegrationFixtures.populatedSnapshot()

    @Before
    fun setUp() {
        database =
            Room
                .inMemoryDatabaseBuilder(
                    InstrumentationRegistry
                        .getInstrumentation()
                        .targetContext,
                    FinoraDatabase::class.java,
                ).build()

        repository = BackupRepositoryImpl(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun emptyDatabaseProducesEmptySnapshot() =
        runTest {
            assertEquals(
                BackupIntegrationFixtures.emptySnapshot(),
                repository.createSnapshot(),
            )
        }

    @Test
    fun snapshotIncludesAllFinancialRecords() =
        runTest {
            seedFinancialData()

            assertEquals(
                snapshot,
                repository.createSnapshot(),
            )
        }

    @Test
    fun snapshotPreservesArchivedAccounts() =
        runTest {
            seedFinancialData()

            val result = repository.createSnapshot()

            assertTrue(
                result.accounts
                    .first {
                        it.id == BackupIntegrationFixtures.destinationAccount.id
                    }.isArchived,
            )
        }

    @Test
    fun snapshotPreservesArchivedCategories() =
        runTest {
            seedFinancialData()

            val result = repository.createSnapshot()

            assertTrue(
                result.categories
                    .first {
                        it.id == BackupIntegrationFixtures.expenseCategory.id
                    }.isArchived,
            )
        }

    @Test
    fun snapshotPreservesDefaultCategories() =
        runTest {
            seedFinancialData()

            val result = repository.createSnapshot()

            assertTrue(
                result.categories
                    .first {
                        it.id == BackupIntegrationFixtures.incomeCategory.id
                    }.isDefault,
            )
        }

    @Test
    fun restoreRecreatesAllFinancialRecords() =
        runTest {
            repository.replaceFinancialData(snapshot)

            assertEquals(
                snapshot,
                repository.createSnapshot(),
            )
        }

    @Test
    fun restoreReplacesExistingRecords() =
        runTest {
            seedFinancialData()

            val replacement =
                BackupIntegrationFixtures.emptySnapshot().copy(
                    accounts =
                        listOf(
                            BackupIntegrationFixtures.account.copy(
                                id = "replacement-account",
                                name = "Replacement",
                            ),
                        ),
                )

            repository.replaceFinancialData(replacement)

            assertEquals(
                replacement,
                repository.createSnapshot(),
            )
        }

    @Test
    fun emptyRestoreRemovesAllFinancialRecords() =
        runTest {
            seedFinancialData()

            repository.replaceFinancialData(
                BackupIntegrationFixtures.emptySnapshot(),
            )

            assertEquals(
                BackupIntegrationFixtures.emptySnapshot(),
                repository.createSnapshot(),
            )
        }

    @Test
    fun repeatedRestoreDoesNotDuplicateRecords() =
        runTest {
            repository.replaceFinancialData(snapshot)
            repository.replaceFinancialData(snapshot)

            assertEquals(
                snapshot,
                repository.createSnapshot(),
            )
        }

    @Test
    fun restorePreservesTransferRelationships() =
        runTest {
            repository.replaceFinancialData(snapshot)

            val restored =
                repository
                    .createSnapshot()
                    .transactions
                    .first {
                        it.id == BackupIntegrationFixtures.transfer.id
                    }

            assertEquals(
                BackupIntegrationFixtures.transfer,
                restored,
            )
        }

    @Test
    fun restorePreservesBudgetRelationships() =
        runTest {
            repository.replaceFinancialData(snapshot)

            assertEquals(
                snapshot.budgets,
                repository.createSnapshot().budgets,
            )
        }

    @Test
    fun accountObserverReadsRestoredData() =
        runTest {
            repository.replaceFinancialData(snapshot)

            val accounts =
                database
                    .accountDao()
                    .observeAccounts()
                    .first()

            assertEquals(
                snapshot.accounts.map { it.id }.toSet(),
                accounts.map { it.id }.toSet(),
            )
        }

    private suspend fun seedFinancialData() {
        val data: FinancialBackupData = snapshot

        data.accounts.forEach {
            database.accountDao().upsertAccount(it.toEntity())
        }

        data.categories.forEach {
            database.categoryDao().upsertCategory(it.toEntity())
        }

        data.transactions.forEach {
            database.transactionDao().upsertTransaction(it.toEntity())
        }

        data.budgets.forEach {
            database.budgetDao().upsertBudget(it.toEntity())
        }
    }
}
