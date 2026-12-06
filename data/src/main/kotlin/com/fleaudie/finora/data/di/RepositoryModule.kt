package com.fleaudie.finora.data.di

import com.fleaudie.finora.data.repository.AccountRepositoryImpl
import com.fleaudie.finora.data.repository.CategoryRepositoryImpl
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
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
}
