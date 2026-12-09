package com.fleaudie.finora.data.local.migration

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.data.local.FinoraDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TransactionMigrationTest {
    @get:Rule
    val migrationHelper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            FinoraDatabase::class.java,
        )

    @Test
    fun migrationFromTwoToThreePreservesExistingData() {
        migrationHelper
            .createDatabase(TEST_DATABASE, 2)
            .apply {
                execSQL(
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

                execSQL(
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
                        'Salary',
                        'INCOME',
                        'salary',
                        '#4CAF50',
                        1000,
                        2000,
                        1,
                        0
                    )
                    """.trimIndent(),
                )

                close()
            }

        val database =
            migrationHelper.runMigrationsAndValidate(
                TEST_DATABASE,
                3,
                true,
                DatabaseMigrations.MIGRATION_2_3,
            )

        database.use { db ->
            db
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

            db
                .query(
                    """
                    SELECT name, type, is_default
                    FROM categories
                    WHERE id = 'category-1'
                    """.trimIndent(),
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals("Salary", cursor.getString(0))
                    assertEquals("INCOME", cursor.getString(1))
                    assertEquals(1, cursor.getInt(2))
                }

            db
                .query("SELECT COUNT(*) FROM transactions")
                .use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
        }
    }

    @Test
    fun migrationFromOneToThreeCreatesAllTables() {
        migrationHelper
            .createDatabase(TEST_DATABASE, 1)
            .close()

        val database =
            migrationHelper.runMigrationsAndValidate(
                TEST_DATABASE,
                3,
                true,
                DatabaseMigrations.MIGRATION_1_2,
                DatabaseMigrations.MIGRATION_2_3,
            )

        database.use { db ->
            db
                .query(
                    """
                    SELECT COUNT(*) FROM sqlite_master
                    WHERE type = 'table'
                    AND name IN (
                        'accounts',
                        'categories',
                        'transactions'
                    )
                    """.trimIndent(),
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(3, cursor.getInt(0))
                }
        }
    }

    companion object {
        private const val TEST_DATABASE = "transaction-migration-test"
    }
}
