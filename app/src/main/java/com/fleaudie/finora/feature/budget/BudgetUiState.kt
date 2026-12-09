package com.fleaudie.finora.feature.budget

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import java.time.YearMonth

data class BudgetUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val budgets: List<BudgetProgress> = emptyList(),
    val categories: List<Category> = emptyList(),
    val currencyCodes: List<String> = emptyList(),
    val form: BudgetFormState? = null,
    val pendingDeletion: Budget? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val hasLoadError: Boolean = false,
    val hasOperationError: Boolean = false,
) {
    val isBusy: Boolean
        get() = isSaving || isDeleting

    val isEmpty: Boolean
        get() = !isLoading && !hasLoadError && budgets.isEmpty()

    val hasOverlay: Boolean
        get() = form != null || pendingDeletion != null

    val canChangeMonth: Boolean
        get() = !isBusy && !hasOverlay

    val canPerformOperation: Boolean
        get() = !isBusy && !isLoading && !hasLoadError

    val canOpenOverlay: Boolean
        get() = canPerformOperation && !hasOverlay

    val availableCategories: List<Category>
        get() =
            categories.filter {
                it.type == CategoryType.EXPENSE &&
                    !it.isArchived
            }

    val availableCurrencies: List<String>
        get() =
            (
                currencyCodes +
                    listOfNotNull(form?.originalBudget?.amount?.currencyCode)
            ).distinct().sorted()

    fun categoryNameFor(id: String): String? = categories.firstOrNull { it.id == id }?.name

    fun canEditBudget(budget: Budget): Boolean =
        canOpenOverlay &&
            budget.month == selectedMonth &&
            availableCategories.any {
                it.id == budget.categoryId
            }

    fun hasConflictingBudget(budget: Budget): Boolean =
        budgets.any {
            it.budget.id != budget.id &&
                it.budget.categoryId == budget.categoryId &&
                it.budget.amount.currencyCode == budget.amount.currencyCode
        }
}
