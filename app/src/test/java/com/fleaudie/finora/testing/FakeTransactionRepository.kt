package com.fleaudie.finora.testing

import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeTransactionRepository : TransactionRepository {
    private val transactions =
        MutableStateFlow<List<Transaction>>(emptyList())

    var shouldFailWrites = false

    override fun observeTransactions(): Flow<List<Transaction>> =
        transactions.map { items ->
            items.sortedWith(
                compareByDescending<Transaction> { it.occurredAt }
                    .thenByDescending { it.createdAt }
                    .thenBy { it.id },
            )
        }

    override fun observeTransaction(id: String): Flow<Transaction?> =
        transactions.map { items ->
            items.firstOrNull { it.id == id }
        }

    override fun observeTransactionsByAccount(accountId: String): Flow<List<Transaction>> =
        observeTransactions().map { items ->
            items.filter {
                it.accountId == accountId ||
                    it.destinationAccountId == accountId
            }
        }

    override suspend fun getTransaction(id: String): Transaction? = transactions.value.firstOrNull { it.id == id }

    override suspend fun saveTransaction(transaction: Transaction) {
        check(!shouldFailWrites) {
            "Transaction write failed."
        }

        transactions.update { items ->
            items.filterNot { it.id == transaction.id } + transaction
        }
    }

    override suspend fun deleteTransaction(id: String) {
        check(!shouldFailWrites) {
            "Transaction delete failed."
        }

        transactions.update { items ->
            items.filterNot { it.id == id }
        }
    }
}
