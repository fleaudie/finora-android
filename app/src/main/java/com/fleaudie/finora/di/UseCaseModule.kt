package com.fleaudie.finora.di

import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import com.fleaudie.finora.domain.usecase.CalculateAccountBalanceUseCase
import com.fleaudie.finora.domain.usecase.CalculateAccountBalancesUseCase
import com.fleaudie.finora.domain.usecase.CalculateDashboardSummaryUseCase
import com.fleaudie.finora.domain.usecase.DeleteTransactionUseCase
import com.fleaudie.finora.domain.usecase.InitializeCategoriesUseCase
import com.fleaudie.finora.domain.usecase.ObserveAccountBalancesUseCase
import com.fleaudie.finora.domain.usecase.ObserveDashboardPeriodUseCase
import com.fleaudie.finora.domain.usecase.ObserveDashboardUseCase
import com.fleaudie.finora.domain.usecase.SaveAccountUseCase
import com.fleaudie.finora.domain.usecase.SaveCategoryUseCase
import com.fleaudie.finora.domain.usecase.SaveTransactionUseCase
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

    @Provides
    fun provideSaveTransactionUseCase(
        repository: TransactionRepository,
        accountRepository: AccountRepository,
        categoryRepository: CategoryRepository,
    ): SaveTransactionUseCase =
        SaveTransactionUseCase(
            repository = repository,
            accountRepository = accountRepository,
            categoryRepository = categoryRepository,
        )

    @Provides
    fun provideDeleteTransactionUseCase(repository: TransactionRepository): DeleteTransactionUseCase =
        DeleteTransactionUseCase(repository)

    @Provides
    fun provideCalculateAccountBalanceUseCase(): CalculateAccountBalanceUseCase = CalculateAccountBalanceUseCase()

    @Provides
    fun provideCalculateAccountBalancesUseCase(
        calculateAccountBalanceUseCase: CalculateAccountBalanceUseCase,
    ): CalculateAccountBalancesUseCase =
        CalculateAccountBalancesUseCase(
            calculateAccountBalanceUseCase = calculateAccountBalanceUseCase,
        )

    @Provides
    fun provideObserveAccountBalancesUseCase(
        accountRepository: AccountRepository,
        transactionRepository: TransactionRepository,
        calculateAccountBalancesUseCase: CalculateAccountBalancesUseCase,
    ): ObserveAccountBalancesUseCase =
        ObserveAccountBalancesUseCase(
            accountRepository = accountRepository,
            transactionRepository = transactionRepository,
            calculateAccountBalancesUseCase = calculateAccountBalancesUseCase,
        )

    @Provides
    fun provideCalculateDashboardSummaryUseCase(): CalculateDashboardSummaryUseCase = CalculateDashboardSummaryUseCase()

    @Provides
    fun provideObserveDashboardPeriodUseCase(): ObserveDashboardPeriodUseCase = ObserveDashboardPeriodUseCase()

    @Provides
    fun provideObserveDashboardUseCase(
        accountRepository: AccountRepository,
        transactionRepository: TransactionRepository,
        calculateAccountBalancesUseCase: CalculateAccountBalancesUseCase,
        calculateDashboardSummaryUseCase: CalculateDashboardSummaryUseCase,
        observeDashboardPeriodUseCase: ObserveDashboardPeriodUseCase,
    ): ObserveDashboardUseCase =
        ObserveDashboardUseCase(
            accountRepository = accountRepository,
            transactionRepository = transactionRepository,
            calculateAccountBalancesUseCase = calculateAccountBalancesUseCase,
            calculateDashboardSummaryUseCase = calculateDashboardSummaryUseCase,
            observeDashboardPeriodUseCase = observeDashboardPeriodUseCase,
        )
}
