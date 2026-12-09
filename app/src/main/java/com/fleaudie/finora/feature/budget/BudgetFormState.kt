package com.fleaudie.finora.feature.budget

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.time.YearMonth
import java.util.UUID

data class BudgetFormState(
    val month: YearMonth,
    val originalBudget: Budget? = null,
    val categoryId: String? = null,
    val currencyCode: String = "TRY",
    val amountInput: String = "",
    val hasValidationError: Boolean = false,
) {
    val isEditing: Boolean
        get() = originalBudget != null

    fun toBudget(categories: List<Category>): Budget? {
        val category =
            categories.firstOrNull {
                it.id == categoryId &&
                    it.type == CategoryType.EXPENSE &&
                    !it.isArchived
            }

        val amount =
            MoneyFormatter
                .parse(
                    input = amountInput,
                    currencyCode = currencyCode,
                )?.takeIf {
                    it.amountInMinorUnits > 0
                }

        return if (category != null && amount != null) {
            Budget(
                id = originalBudget?.id ?: UUID.randomUUID().toString(),
                categoryId = category.id,
                month = month,
                amount = amount,
            )
        } else {
            null
        }
    }
}

internal fun Budget.toFormState(): BudgetFormState =
    BudgetFormState(
        month = month,
        originalBudget = this,
        categoryId = categoryId,
        currencyCode = amount.currencyCode,
        amountInput = MoneyFormatter.toInput(amount),
    )
