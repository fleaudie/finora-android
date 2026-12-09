package com.fleaudie.finora.data.di

import android.content.Context
import androidx.room.Room
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.dao.AccountDao
import com.fleaudie.finora.data.local.dao.BudgetDao
import com.fleaudie.finora.data.local.dao.CategoryDao
import com.fleaudie.finora.data.local.dao.TransactionDao
import com.fleaudie.finora.data.local.migration.DatabaseMigrations
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideFinoraDatabase(
        @ApplicationContext context: Context,
    ): FinoraDatabase =
        Room
            .databaseBuilder(
                context,
                FinoraDatabase::class.java,
                "finora.db",
            ).addMigrations(
                DatabaseMigrations.MIGRATION_1_2,
                DatabaseMigrations.MIGRATION_2_3,
                DatabaseMigrations.MIGRATION_3_4,
            ).build()

    @Provides
    fun provideAccountDao(database: FinoraDatabase): AccountDao = database.accountDao()

    @Provides
    fun provideCategoryDao(database: FinoraDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideTransactionDao(database: FinoraDatabase): TransactionDao = database.transactionDao()

    @Provides
    fun provideBudgetDao(database: FinoraDatabase): BudgetDao = database.budgetDao()
}
