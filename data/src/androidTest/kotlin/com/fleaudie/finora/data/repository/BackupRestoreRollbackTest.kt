package com.fleaudie.finora.data.repository

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.testing.BackupIntegrationFixtures
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupRestoreRollbackTest {
    private lateinit var database: FinoraDatabase
    private lateinit var repository: BackupRepositoryImpl

    private val original =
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
    fun duplicateAccountRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().let { data ->
                    data.copy(
                        accounts = data.accounts + data.accounts.first(),
                    )
                }

            assertRestoreRollsBack(invalid)
        }

    @Test
    fun duplicateCategoryRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().let { data ->
                    data.copy(
                        categories = data.categories + data.categories.first(),
                    )
                }

            assertRestoreRollsBack(invalid)
        }

    @Test
    fun duplicateTransactionRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().let { data ->
                    data.copy(
                        transactions =
                            data.transactions + data.transactions.first(),
                    )
                }

            assertRestoreRollsBack(invalid)
        }

    @Test
    fun missingTransactionAccountRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().let { data ->
                    data.copy(
                        transactions =
                            listOf(
                                data.transactions.first().copy(
                                    accountId = "missing-account",
                                ),
                            ),
                    )
                }

            assertRestoreRollsBack(invalid)
        }

    @Test
    fun missingTransactionCategoryRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().let { data ->
                    data.copy(
                        transactions =
                            listOf(
                                data.transactions.first().copy(
                                    categoryId = "missing-category",
                                ),
                            ),
                    )
                }

            assertRestoreRollsBack(invalid)
        }

    @Test
    fun missingTransferDestinationRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().copy(
                    transactions =
                        listOf(
                            BackupIntegrationFixtures.transfer.copy(
                                destinationAccountId = "missing-account",
                            ),
                        ),
                )

            assertRestoreRollsBack(invalid)
        }

    @Test
    fun missingBudgetCategoryRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().copy(
                    budgets =
                        listOf(
                            BackupIntegrationFixtures.budget.copy(
                                categoryId = "missing-category",
                            ),
                        ),
                )

            assertRestoreRollsBack(invalid)
        }

    @Test
    fun duplicateBudgetCombinationRollsBackRestore() =
        runTest {
            val invalid =
                replacementSnapshot().let { data ->
                    data.copy(
                        budgets =
                            data.budgets +
                                data.budgets.first().copy(
                                    id = "duplicate-budget",
                                ),
                    )
                }

            assertRestoreRollsBack(invalid)
        }

    private fun replacementSnapshot(): FinancialBackupData =
        original.copy(
            accounts =
                original.accounts.map {
                    it.copy(name = "${it.name} restored")
                },
            categories =
                original.categories.map {
                    it.copy(name = "${it.name} restored")
                },
            transactions =
                original.transactions.map {
                    it.copy(note = "Restored transaction")
                },
        )

    private suspend fun assertRestoreRollsBack(invalid: FinancialBackupData) {
        repository.replaceFinancialData(original)

        val beforeRestore = repository.createSnapshot()

        try {
            repository.replaceFinancialData(invalid)
            fail("Expected restore to fail with a constraint violation.")
        } catch (_: SQLiteConstraintException) {
            // Expected database constraint violation.
        }

        assertEquals(
            beforeRestore,
            repository.createSnapshot(),
        )
    }
}
