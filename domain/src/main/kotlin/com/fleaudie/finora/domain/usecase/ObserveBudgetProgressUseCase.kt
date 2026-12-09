package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.domain.repository.BudgetRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.YearMonth
import java.time.ZoneId

class ObserveBudgetProgressUseCase(
    private val budgetRepository: BudgetRepository,
    private val transactionRepository: TransactionRepository,
    private val calculateBudgetProgressUseCase: CalculateBudgetProgressUseCase,
) {
    operator fun invoke(
        month: YearMonth,
        zoneId: ZoneId,
    ): Flow<List<BudgetProgress>> =
        combine(
            budgetRepository.observeBudgetsByMonth(month),
            transactionRepository.observeTransactions(),
        ) { budgets, transactions ->
            budgets.map { budget ->
                calculateBudgetProgressUseCase(
                    budget = budget,
                    transactions = transactions,
                    zoneId = zoneId,
                )
            }
        }.distinctUntilChanged()
}
