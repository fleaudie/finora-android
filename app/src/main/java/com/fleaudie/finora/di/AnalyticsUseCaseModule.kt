package com.fleaudie.finora.di

import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import com.fleaudie.finora.domain.usecase.CalculateAnalyticsUseCase
import com.fleaudie.finora.domain.usecase.CalculateCashFlowUseCase
import com.fleaudie.finora.domain.usecase.CalculateCategoryBreakdownUseCase
import com.fleaudie.finora.domain.usecase.CalculateMonthlyTrendsUseCase
import com.fleaudie.finora.domain.usecase.CalculatePeriodComparisonUseCase
import com.fleaudie.finora.domain.usecase.GenerateAnalyticsCsvUseCase
import com.fleaudie.finora.domain.usecase.ObserveAnalyticsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AnalyticsUseCaseModule {
    @Provides
    fun provideCalculateCashFlowUseCase(): CalculateCashFlowUseCase = CalculateCashFlowUseCase()

    @Provides
    fun provideCalculateCategoryBreakdownUseCase(): CalculateCategoryBreakdownUseCase =
        CalculateCategoryBreakdownUseCase()

    @Provides
    fun provideCalculateMonthlyTrendsUseCase(
        calculateCashFlowUseCase: CalculateCashFlowUseCase,
    ): CalculateMonthlyTrendsUseCase =
        CalculateMonthlyTrendsUseCase(
            calculateCashFlowUseCase = calculateCashFlowUseCase,
        )

    @Provides
    fun provideCalculatePeriodComparisonUseCase(
        calculateCashFlowUseCase: CalculateCashFlowUseCase,
    ): CalculatePeriodComparisonUseCase =
        CalculatePeriodComparisonUseCase(
            calculateCashFlowUseCase = calculateCashFlowUseCase,
        )

    @Provides
    fun provideCalculateAnalyticsUseCase(
        calculateCashFlowUseCase: CalculateCashFlowUseCase,
        calculateCategoryBreakdownUseCase: CalculateCategoryBreakdownUseCase,
        calculateMonthlyTrendsUseCase: CalculateMonthlyTrendsUseCase,
        calculatePeriodComparisonUseCase: CalculatePeriodComparisonUseCase,
    ): CalculateAnalyticsUseCase =
        CalculateAnalyticsUseCase(
            calculateCashFlowUseCase = calculateCashFlowUseCase,
            calculateCategoryBreakdownUseCase = calculateCategoryBreakdownUseCase,
            calculateMonthlyTrendsUseCase = calculateMonthlyTrendsUseCase,
            calculatePeriodComparisonUseCase = calculatePeriodComparisonUseCase,
        )

    @Provides
    fun provideObserveAnalyticsUseCase(
        transactionRepository: TransactionRepository,
        categoryRepository: CategoryRepository,
        calculateAnalyticsUseCase: CalculateAnalyticsUseCase,
    ): ObserveAnalyticsUseCase =
        ObserveAnalyticsUseCase(
            transactionRepository = transactionRepository,
            categoryRepository = categoryRepository,
            calculateAnalyticsUseCase = calculateAnalyticsUseCase,
        )

    @Provides
    fun provideGenerateAnalyticsCsvUseCase(): GenerateAnalyticsCsvUseCase = GenerateAnalyticsCsvUseCase()
}
