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
class DatabaseMigrationTest {
    @get:Rule
    val migrationHelper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            FinoraDatabase::class.java,
        )

    @Test
    fun migrationFromOneToTwoPreservesAccounts() {
        migrationHelper
            .createDatabase(TEST_DATABASE, 1)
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

                close()
            }

        val database =
            migrationHelper.runMigrationsAndValidate(
                TEST_DATABASE,
                2,
                true,
                DatabaseMigrations.MIGRATION_1_2,
            )

        database.use { db ->
            db
                .query(
                    "SELECT * FROM accounts WHERE id = 'account-1'",
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())

                    assertEquals(
                        "Main Bank",
                        cursor.getString(
                            cursor.getColumnIndexOrThrow("name"),
                        ),
                    )

                    assertEquals(
                        150000L,
                        cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                "opening_balance_minor_units",
                            ),
                        ),
                    )

                    assertEquals(
                        "TRY",
                        cursor.getString(
                            cursor.getColumnIndexOrThrow("currency_code"),
                        ),
                    )
                }
        }
    }

    @Test
    fun migrationFromOneToTwoCreatesCategoriesTable() {
        migrationHelper
            .createDatabase(TEST_DATABASE, 1)
            .close()

        val database =
            migrationHelper.runMigrationsAndValidate(
                TEST_DATABASE,
                2,
                true,
                DatabaseMigrations.MIGRATION_1_2,
            )

        database.use { db ->
            db
                .query(
                    "SELECT COUNT(*) FROM categories",
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    assertEquals(0, cursor.getInt(0))
                }
        }
    }

    companion object {
        private const val TEST_DATABASE = "migration-test"
    }
}
