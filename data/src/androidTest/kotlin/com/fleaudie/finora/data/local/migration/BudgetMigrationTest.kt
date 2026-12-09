package com.fleaudie.finora.data.local.migration

import android.database.sqlite.SQLiteConstraintException
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.data.local.FinoraDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BudgetMigrationTest {
    @get:Rule
    val migrationHelper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            FinoraDatabase::class.java,
        )

    @Test
    fun migrationFromThreeToFourPreservesExistingData() {
        migrateFromThreeToFour().use { database ->
            assertExistingData(database)

            assertCount(
                database = database,
                query = "SELECT COUNT(*) FROM budgets",
                expected = 0,
            )
        }
    }

    @Test
    fun migrationFromOneToFourCreatesAllTables() {
        migrationHelper
            .createDatabase(TEST_DATABASE, 1)
            .close()

        migrationHelper
            .runMigrationsAndValidate(
                TEST_DATABASE,
                4,
                true,
                DatabaseMigrations.MIGRATION_1_2,
                DatabaseMigrations.MIGRATION_2_3,
                DatabaseMigrations.MIGRATION_3_4,
            ).use { database ->
                assertCount(
                    database = database,
                    query =
                        """
                        SELECT COUNT(*) FROM sqlite_master
                        WHERE type = 'table'
                        AND name IN (
                            'accounts',
                            'categories',
                            'transactions',
                            'budgets'
                        )
                        """.trimIndent(),
                    expected = 4,
                )
            }
    }

    @Test
    fun migratedDatabaseAcceptsValidBudget() {
        migrateFromThreeToFour().use { database ->
            insertBudget(database, "budget-1")

            database
                .query(
                    """
                    SELECT category_id,
                           year_month,
                           amount_minor_units,
                           currency_code
                    FROM budgets
                    WHERE id = 'budget-1'
                    """.trimIndent(),
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("category-1", cursor.getString(0))
                    assertEquals("2026-12", cursor.getString(1))
                    assertEquals(10000L, cursor.getLong(2))
                    assertEquals("TRY", cursor.getString(3))
                }
        }
    }

    @Test
    fun uniqueConstraintRejectsDuplicateBudget() {
        migrateFromThreeToFour().use { database ->
            insertBudget(database, "budget-1")

            assertConstraintViolation {
                insertBudget(database, "budget-2")
            }

            assertCount(
                database = database,
                query = "SELECT COUNT(*) FROM budgets",
                expected = 1,
            )
        }
    }

    @Test
    fun uniqueConstraintAllowsDifferentCurrencies() {
        migrateFromThreeToFour().use { database ->
            insertBudget(database, "budget-1")

            insertBudget(
                database = database,
                id = "budget-2",
                currencyCode = "USD",
            )

            assertCount(
                database = database,
                query = "SELECT COUNT(*) FROM budgets",
                expected = 2,
            )
        }
    }

    @Test
    fun foreignKeyRejectsMissingCategory() {
        migrateFromThreeToFour().use { database ->
            database.execSQL("PRAGMA foreign_keys = ON")

            assertConstraintViolation {
                insertBudget(
                    database = database,
                    id = "invalid-budget",
                    categoryId = "missing-category",
                )
            }

            assertCount(
                database = database,
                query = "SELECT COUNT(*) FROM budgets",
                expected = 0,
            )
        }
    }

    @Test
    fun deletingBudgetPreservesExistingTransactions() {
        migrateFromThreeToFour().use { database ->
            insertBudget(database, "budget-1")

            database.execSQL(
                "DELETE FROM budgets WHERE id = 'budget-1'",
            )

            assertCount(
                database = database,
                query = "SELECT COUNT(*) FROM budgets",
                expected = 0,
            )

            assertExistingData(database)
        }
    }

    private fun migrateFromThreeToFour(): SupportSQLiteDatabase {
        migrationHelper
            .createDatabase(TEST_DATABASE, 3)
            .use { database ->
                seedExistingData(database)
            }

        return migrationHelper.runMigrationsAndValidate(
            TEST_DATABASE,
            4,
            true,
            DatabaseMigrations.MIGRATION_3_4,
        )
    }

    private fun seedExistingData(database: SupportSQLiteDatabase) {
        database.execSQL(
            """
            INSERT INTO accounts (
                id,
                name,
                type,
                opening_balance_minor_units,
                currency_code,
                created_at,
                updated_at,
                is_archived
            ) VALUES (
                'account-1',
                'Main Bank',
                'BANK_ACCOUNT',
                150000,
                'TRY',
                1000,
                2000,
                0
            )
            """.trimIndent(),
        )

        database.execSQL(
            """
            INSERT INTO categories (
                id,
                name,
                type,
                icon,
                color,
                created_at,
                updated_at,
                is_default,
                is_archived
            ) VALUES (
                'category-1',
                'Groceries',
                'EXPENSE',
                'groceries',
                '#4CAF50',
                1000,
                2000,
                0,
                0
            )
            """.trimIndent(),
        )

        database.execSQL(
            """
            INSERT INTO transactions (
                id,
                type,
                amount_minor_units,
                currency_code,
                account_id,
                category_id,
                destination_account_id,
                note,
                occurred_at,
                created_at,
                updated_at
            ) VALUES (
                'transaction-1',
                'EXPENSE',
                5000,
                'TRY',
                'account-1',
                'category-1',
                NULL,
                'Existing expense',
                1000,
                1000,
                1000
            )
            """.trimIndent(),
        )
    }

    private fun assertExistingData(database: SupportSQLiteDatabase) {
        database
            .query(
                """
                SELECT name, opening_balance_minor_units, currency_code
                FROM accounts
                WHERE id = 'account-1'
                """.trimIndent(),
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Main Bank", cursor.getString(0))
                assertEquals(150000L, cursor.getLong(1))
                assertEquals("TRY", cursor.getString(2))
            }

        database
            .query(
                """
                SELECT name, type
                FROM categories
                WHERE id = 'category-1'
                """.trimIndent(),
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Groceries", cursor.getString(0))
                assertEquals("EXPENSE", cursor.getString(1))
            }

        database
            .query(
                """
                SELECT amount_minor_units,
                       currency_code,
                       account_id,
                       category_id,
                       note
                FROM transactions
                WHERE id = 'transaction-1'
                """.trimIndent(),
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(5000L, cursor.getLong(0))
                assertEquals("TRY", cursor.getString(1))
                assertEquals("account-1", cursor.getString(2))
                assertEquals("category-1", cursor.getString(3))
                assertEquals("Existing expense", cursor.getString(4))
            }
    }

    private fun insertBudget(
        database: SupportSQLiteDatabase,
        id: String,
        categoryId: String = "category-1",
        currencyCode: String = "TRY",
    ) {
        database.execSQL(
            """
            INSERT INTO budgets (
                id,
                category_id,
                year_month,
                amount_minor_units,
                currency_code
            ) VALUES (?, ?, ?, ?, ?)
            """.trimIndent(),
            arrayOf(
                id,
                categoryId,
                "2026-12",
                10000L,
                currencyCode,
            ),
        )
    }

    private fun assertCount(
        database: SupportSQLiteDatabase,
        query: String,
        expected: Int,
    ) {
        database.query(query).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(expected, cursor.getInt(0))
        }
    }

    private fun assertConstraintViolation(operation: () -> Unit) {
        val result = runCatching(operation)

        assertTrue(
            result.exceptionOrNull() is SQLiteConstraintException,
        )
    }

    companion object {
        private const val TEST_DATABASE = "budget-migration-test"
    }
}
