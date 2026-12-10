package com.fleaudie.finora.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.fleaudie.finora.data.local.entity.AccountEntity
import com.fleaudie.finora.data.local.entity.BudgetEntity
import com.fleaudie.finora.data.local.entity.CategoryEntity
import com.fleaudie.finora.data.local.entity.TransactionEntity

@Dao
interface BackupReadDao {
    @Query("SELECT * FROM accounts ORDER BY id ASC")
    suspend fun getAccounts(): List<AccountEntity>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    suspend fun getCategories(): List<CategoryEntity>

    @Query("SELECT * FROM transactions ORDER BY id ASC")
    suspend fun getTransactions(): List<TransactionEntity>

    @Query("SELECT * FROM budgets ORDER BY id ASC")
    suspend fun getBudgets(): List<BudgetEntity>
}
