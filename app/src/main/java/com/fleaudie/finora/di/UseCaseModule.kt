package com.fleaudie.finora.di

import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.usecase.InitializeCategoriesUseCase
import com.fleaudie.finora.domain.usecase.SaveAccountUseCase
import com.fleaudie.finora.domain.usecase.SaveCategoryUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    fun provideSaveAccountUseCase(repository: AccountRepository): SaveAccountUseCase = SaveAccountUseCase(repository)

    @Provides
    fun provideInitializeCategoriesUseCase(repository: CategoryRepository): InitializeCategoriesUseCase =
        InitializeCategoriesUseCase(repository)

    @Provides
    fun provideSaveCategoryUseCase(repository: CategoryRepository): SaveCategoryUseCase =
        SaveCategoryUseCase(repository)
}
