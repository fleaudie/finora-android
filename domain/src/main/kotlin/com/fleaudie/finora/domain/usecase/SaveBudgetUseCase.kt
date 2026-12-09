package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.domain.repository.BudgetRepository
import com.fleaudie.finora.domain.repository.CategoryRepository

class SaveBudgetUseCase(
    private val repository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(budget: Budget) {
        require(budget.id.isNotBlank()) {
            "Budget ID must not be blank."
        }

        require(budget.categoryId.isNotBlank()) {
            "Category ID must not be blank."
        }

        require(budget.amount.amountInMinorUnits > 0) {
            "Budget amount must be positive."
        }

        val category =
            requireNotNull(
                categoryRepository.getCategory(budget.categoryId),
            ) {
                "Category does not exist."
            }

        require(!category.isArchived) {
            "Category is archived."
        }

        require(category.type == CategoryType.EXPENSE) {
            "Budget category must be an expense category."
        }

        repository.saveBudget(budget)
    }
}
