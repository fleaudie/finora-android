package com.fleaudie.finora.testing

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.YearMonth

internal class FakeBudgetRepository(
    initialBudgets: List<Budget> = emptyList(),
) : BudgetRepository {
    private val budgets = MutableStateFlow(initialBudgets)

    var saveException: Exception? = null
    var deleteException: Exception? = null
    var saveCallCount = 0
        private set
    var deleteCallCount = 0
        private set

    override fun observeBudgetsByMonth(month: YearMonth): Flow<List<Budget>> =
        budgets
            .map { items ->
                items.filter { it.month == month }
            }.distinctUntilChanged()

    override fun observeBudget(id: String): Flow<Budget?> =
        budgets
            .map { items ->
                items.firstOrNull { it.id == id }
            }.distinctUntilChanged()

    override suspend fun getBudget(id: String): Budget? = budgets.value.firstOrNull { it.id == id }

    override suspend fun saveBudget(budget: Budget) {
        saveCallCount++

        saveException?.let { throw it }

        budgets.update { items ->
            items.filterNot { it.id == budget.id } + budget
        }
    }

    override suspend fun deleteBudget(id: String) {
        deleteCallCount++

        deleteException?.let { throw it }

        budgets.update { items ->
            items.filterNot { it.id == id }
        }
    }

    fun setBudgets(items: List<Budget>) {
        budgets.value = items
    }
}
