package com.fleaudie.finora.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fleaudie.finora.data.local.entity.AccountEntity
import com.fleaudie.finora.data.local.entity.BudgetEntity
import com.fleaudie.finora.data.local.entity.CategoryEntity
import com.fleaudie.finora.data.local.entity.TransactionEntity

@Dao
interface BackupWriteDao {
    @Query("DELETE FROM transactions")
    suspend fun deleteTransactions()

    @Query("DELETE FROM budgets")
    suspend fun deleteBudgets()

    @Query("DELETE FROM categories")
    suspend fun deleteCategories()

    @Query("DELETE FROM accounts")
    suspend fun deleteAccounts()

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccounts(accounts: List<AccountEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBudgets(budgets: List<BudgetEntity>)
}
