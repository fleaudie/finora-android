package com.fleaudie.finora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fleaudie.finora.data.local.dao.AccountDao
import com.fleaudie.finora.data.local.dao.CategoryDao
import com.fleaudie.finora.data.local.entity.AccountEntity
import com.fleaudie.finora.data.local.entity.CategoryEntity

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class FinoraDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao

    abstract fun categoryDao(): CategoryDao
}
