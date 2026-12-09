package com.fleaudie.finora.domain.repository

import com.fleaudie.finora.core.model.Budget
import kotlinx.coroutines.flow.Flow
import java.time.YearMonth

interface BudgetRepository {
    fun observeBudgetsByMonth(month: YearMonth): Flow<List<Budget>>

    fun observeBudget(id: String): Flow<Budget?>

    suspend fun getBudget(id: String): Budget?

    suspend fun saveBudget(budget: Budget)

    suspend fun deleteBudget(id: String)
}
