package com.fleaudie.finora.feature.budget

import com.fleaudie.finora.core.model.Budget
import java.time.YearMonth

sealed interface BudgetUiAction {
    data object PreviousMonth : BudgetUiAction

    data object NextMonth : BudgetUiAction

    data object CurrentMonth : BudgetUiAction

    data class SelectMonth(
        val month: YearMonth,
    ) : BudgetUiAction

    data object OpenCreateForm : BudgetUiAction

    data class OpenEditForm(
        val budget: Budget,
    ) : BudgetUiAction

    data object CloseForm : BudgetUiAction

    data class CategoryChanged(
        val categoryId: String,
    ) : BudgetUiAction

    data class CurrencyChanged(
        val currencyCode: String,
    ) : BudgetUiAction

    data class AmountChanged(
        val amount: String,
    ) : BudgetUiAction

    data object SaveBudget : BudgetUiAction

    data class RequestDeletion(
        val budget: Budget,
    ) : BudgetUiAction

    data object CancelDeletion : BudgetUiAction

    data object ConfirmDeletion : BudgetUiAction

    data object DismissError : BudgetUiAction

    data object Retry : BudgetUiAction
}
