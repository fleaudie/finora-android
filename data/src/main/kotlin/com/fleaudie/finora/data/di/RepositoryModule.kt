package com.fleaudie.finora.data.di

import com.fleaudie.finora.data.repository.AccountRepositoryImpl
import com.fleaudie.finora.data.repository.BudgetRepositoryImpl
import com.fleaudie.finora.data.repository.CategoryRepositoryImpl
import com.fleaudie.finora.data.repository.SettingsRepositoryImpl
import com.fleaudie.finora.data.repository.TransactionRepositoryImpl
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.BudgetRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.repository.SettingsRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAccountRepository(implementation: AccountRepositoryImpl): AccountRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(implementation: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(implementation: TransactionRepositoryImpl): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(implementation: BudgetRepositoryImpl): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(implementation: SettingsRepositoryImpl): SettingsRepository
}
