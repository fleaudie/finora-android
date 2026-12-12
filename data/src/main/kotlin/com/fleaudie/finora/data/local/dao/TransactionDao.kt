package com.fleaudie.finora.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.fleaudie.finora.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query(
        """
        SELECT * FROM transactions
        ORDER BY occurred_at DESC, created_at DESC, id ASC
        """,
    )
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE id = :id
        """,
    )
    fun observeTransaction(id: String): Flow<TransactionEntity?>

    @Query(
        """
        SELECT * FROM transactions
        WHERE account_id = :accountId
           OR destination_account_id = :accountId
        ORDER BY occurred_at DESC, created_at DESC, id ASC
        """,
    )
    fun observeTransactionsByAccount(accountId: String): Flow<List<TransactionEntity>>

    @Query(
        """
        SELECT * FROM transactions
        WHERE account_id = :accountId
           OR destination_account_id = :accountId
        """,
    )
    suspend fun getTransactionsByAccount(accountId: String): List<TransactionEntity>

    @Query(
        """
        SELECT * FROM transactions
        WHERE id = :id
        """,
    )
    suspend fun getTransaction(id: String): TransactionEntity?

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM transactions
            WHERE account_id = :accountId
               OR destination_account_id = :accountId
        )
        """,
    )
    suspend fun hasTransactionsForAccount(accountId: String): Boolean

    @Upsert
    suspend fun upsertTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: String)
}
