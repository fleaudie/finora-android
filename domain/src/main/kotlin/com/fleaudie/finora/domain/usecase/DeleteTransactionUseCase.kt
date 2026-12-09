package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.domain.repository.TransactionRepository

class DeleteTransactionUseCase(
    private val repository: TransactionRepository,
) {
    suspend operator fun invoke(id: String) {
        require(id.isNotBlank()) {
            "Transaction ID must not be blank."
        }

        repository.deleteTransaction(id)
    }
}
