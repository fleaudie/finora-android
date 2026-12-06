package com.fleaudie.finora.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.fleaudie.finora.data.local.dao.AccountDao
import com.fleaudie.finora.data.local.entity.AccountEntity

@Database(
    entities = [
        AccountEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class FinoraDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
}
