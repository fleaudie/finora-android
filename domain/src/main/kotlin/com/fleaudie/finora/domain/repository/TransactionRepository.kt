package com.fleaudie.finora.domain.repository

import com.fleaudie.finora.core.model.Transaction
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun observeTransactions(): Flow<List<Transaction>>

    fun observeTransaction(id: String): Flow<Transaction?>

    fun observeTransactionsByAccount(accountId: String): Flow<List<Transaction>>

    suspend fun getTransaction(id: String): Transaction?

    suspend fun saveTransaction(transaction: Transaction)

    suspend fun deleteTransaction(id: String)
}
