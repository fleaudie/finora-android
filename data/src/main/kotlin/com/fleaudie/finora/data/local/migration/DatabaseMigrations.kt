package com.fleaudie.finora.data.local.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

internal object DatabaseMigrations {
    val MIGRATION_1_2 =
        object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS categories (
                        id TEXT NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        icon TEXT NOT NULL,
                        color TEXT NOT NULL,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        is_default INTEGER NOT NULL,
                        is_archived INTEGER NOT NULL,
                        PRIMARY KEY(id)
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                        index_categories_type_is_archived
                    ON categories (type, is_archived)
                    """.trimIndent(),
                )
            }
        }

    val MIGRATION_2_3 =
        object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS transactions (
                        id TEXT NOT NULL,
                        type TEXT NOT NULL,
                        amount_minor_units INTEGER NOT NULL,
                        currency_code TEXT NOT NULL,
                        account_id TEXT NOT NULL,
                        category_id TEXT,
                        destination_account_id TEXT,
                        note TEXT NOT NULL,
                        occurred_at INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL,
                        PRIMARY KEY(id),
                        FOREIGN KEY(account_id)
                            REFERENCES accounts(id)
                            ON UPDATE NO ACTION ON DELETE RESTRICT,
                        FOREIGN KEY(destination_account_id)
                            REFERENCES accounts(id)
                            ON UPDATE NO ACTION ON DELETE RESTRICT,
                        FOREIGN KEY(category_id)
                            REFERENCES categories(id)
                            ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                        index_transactions_account_id
                    ON transactions (account_id)
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                        index_transactions_destination_account_id
                    ON transactions (destination_account_id)
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                        index_transactions_category_id
                    ON transactions (category_id)
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                        index_transactions_occurred_at
                    ON transactions (occurred_at)
                    """.trimIndent(),
                )
            }
        }

    val MIGRATION_3_4 =
        object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS budgets (
                        id TEXT NOT NULL,
                        category_id TEXT NOT NULL,
                        year_month TEXT NOT NULL,
                        amount_minor_units INTEGER NOT NULL,
                        currency_code TEXT NOT NULL,
                        PRIMARY KEY(id),
                        FOREIGN KEY(category_id)
                            REFERENCES categories(id)
                            ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS
                        index_budgets_category_id_year_month_currency_code
                    ON budgets (category_id, year_month, currency_code)
                    """.trimIndent(),
                )

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                        index_budgets_year_month
                    ON budgets (year_month)
                    """.trimIndent(),
                )
            }
        }
}
