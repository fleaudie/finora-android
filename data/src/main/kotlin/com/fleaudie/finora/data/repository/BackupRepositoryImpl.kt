package com.fleaudie.finora.data.repository

import androidx.room.withTransaction
import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.mapper.toDomain
import com.fleaudie.finora.data.mapper.toEntity
import com.fleaudie.finora.domain.repository.BackupRepository
import javax.inject.Inject

class BackupRepositoryImpl
    @Inject
    constructor(
        private val database: FinoraDatabase,
    ) : BackupRepository {
        private val readDao = database.backupReadDao()
        private val writeDao = database.backupWriteDao()

        override suspend fun createSnapshot(): FinancialBackupData =
            database.withTransaction {
                FinancialBackupData(
                    accounts = readDao.getAccounts().map { it.toDomain() },
                    categories = readDao.getCategories().map { it.toDomain() },
                    transactions = readDao.getTransactions().map { it.toDomain() },
                    budgets = readDao.getBudgets().map { it.toDomain() },
                )
            }

        override suspend fun replaceFinancialData(data: FinancialBackupData) {
            database.withTransaction {
                clearFinancialData()
                insertFinancialData(data)
            }
        }

        private suspend fun clearFinancialData() {
            writeDao.deleteTransactions()
            writeDao.deleteBudgets()
            writeDao.deleteCategories()
            writeDao.deleteAccounts()
        }

        private suspend fun insertFinancialData(data: FinancialBackupData) {
            writeDao.insertAccounts(data.accounts.map { it.toEntity() })
            writeDao.insertCategories(data.categories.map { it.toEntity() })
            writeDao.insertTransactions(data.transactions.map { it.toEntity() })
            writeDao.insertBudgets(data.budgets.map { it.toEntity() })
        }
    }
