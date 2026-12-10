package com.fleaudie.finora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fleaudie.finora.data.local.dao.AccountDao
import com.fleaudie.finora.data.local.dao.BackupReadDao
import com.fleaudie.finora.data.local.dao.BackupWriteDao
import com.fleaudie.finora.data.local.dao.BudgetDao
import com.fleaudie.finora.data.local.dao.CategoryDao
import com.fleaudie.finora.data.local.dao.TransactionDao
import com.fleaudie.finora.data.local.entity.AccountEntity
import com.fleaudie.finora.data.local.entity.BudgetEntity
import com.fleaudie.finora.data.local.entity.CategoryEntity
import com.fleaudie.finora.data.local.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        BudgetEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class FinoraDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao

    abstract fun categoryDao(): CategoryDao

    abstract fun transactionDao(): TransactionDao

    abstract fun budgetDao(): BudgetDao

    abstract fun backupReadDao(): BackupReadDao

    abstract fun backupWriteDao(): BackupWriteDao
}
