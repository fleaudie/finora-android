package com.fleaudie.finora.feature.dashboard

import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.core.model.BudgetStatus

internal sealed interface DashboardBudgetUiState {
    data object Loading : DashboardBudgetUiState

    data object Error : DashboardBudgetUiState

    data class Content(
        val budgets: List<BudgetProgress>,
    ) : DashboardBudgetUiState {
        val totalCount: Int
            get() = budgets.size

        val normalCount: Int
            get() = countByStatus(BudgetStatus.NORMAL)

        val warningCount: Int
            get() = countByStatus(BudgetStatus.WARNING)

        val limitReachedCount: Int
            get() = countByStatus(BudgetStatus.LIMIT_REACHED)

        val exceededCount: Int
            get() = countByStatus(BudgetStatus.EXCEEDED)

        private fun countByStatus(status: BudgetStatus): Int = budgets.count { it.status == status }
    }
}
