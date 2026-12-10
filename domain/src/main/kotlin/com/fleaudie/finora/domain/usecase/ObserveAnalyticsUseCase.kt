package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AnalyticsData
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class ObserveAnalyticsUseCase(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val calculateAnalyticsUseCase: CalculateAnalyticsUseCase,
) {
    operator fun invoke(period: AnalyticsPeriod): Flow<AnalyticsData> =
        combine(
            transactionRepository.observeTransactions(),
            categoryRepository.observeCategories(),
        ) { transactions, categories ->
            calculateAnalyticsUseCase(
                transactions = transactions,
                categories = categories,
                period = period,
            )
        }.distinctUntilChanged()
}
