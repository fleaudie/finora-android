package com.fleaudie.finora.di

import com.fleaudie.finora.domain.repository.BudgetRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import com.fleaudie.finora.domain.usecase.CalculateBudgetProgressUseCase
import com.fleaudie.finora.domain.usecase.DeleteBudgetUseCase
import com.fleaudie.finora.domain.usecase.ObserveBudgetProgressUseCase
import com.fleaudie.finora.domain.usecase.SaveBudgetUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object BudgetUseCaseModule {
    @Provides
    fun provideSaveBudgetUseCase(
        repository: BudgetRepository,
        categoryRepository: CategoryRepository,
    ): SaveBudgetUseCase =
        SaveBudgetUseCase(
            repository = repository,
            categoryRepository = categoryRepository,
        )

    @Provides
    fun provideDeleteBudgetUseCase(repository: BudgetRepository): DeleteBudgetUseCase = DeleteBudgetUseCase(repository)

    @Provides
    fun provideCalculateBudgetProgressUseCase(): CalculateBudgetProgressUseCase = CalculateBudgetProgressUseCase()

    @Provides
    fun provideObserveBudgetProgressUseCase(
        budgetRepository: BudgetRepository,
        transactionRepository: TransactionRepository,
        calculateBudgetProgressUseCase: CalculateBudgetProgressUseCase,
    ): ObserveBudgetProgressUseCase =
        ObserveBudgetProgressUseCase(
            budgetRepository = budgetRepository,
            transactionRepository = transactionRepository,
            calculateBudgetProgressUseCase = calculateBudgetProgressUseCase,
        )
}
