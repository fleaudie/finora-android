package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.domain.repository.BudgetRepository

class DeleteBudgetUseCase(
    private val repository: BudgetRepository,
) {
    suspend operator fun invoke(id: String) {
        require(id.isNotBlank()) {
            "Budget ID must not be blank."
        }

        repository.deleteBudget(id)
    }
}
