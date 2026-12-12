package com.fleaudie.finora.data.repository

import androidx.room.withTransaction
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.dao.TransactionDao
import com.fleaudie.finora.data.mapper.toDomain
import com.fleaudie.finora.data.mapper.toEntity
import com.fleaudie.finora.domain.repository.TransactionRepository
import com.fleaudie.finora.domain.usecase.CalculateAccountBalanceUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class TransactionRepositoryImpl
    @Inject
    constructor(
        private val database: FinoraDatabase,
        private val transactionDao: TransactionDao,
    ) : TransactionRepository {
        override fun observeTransactions(): Flow<List<Transaction>> =
            transactionDao.observeTransactions().map { entities ->
                entities.map { it.toDomain() }
            }

        override fun observeTransaction(id: String): Flow<Transaction?> =
            transactionDao.observeTransaction(id).map { entity ->
                entity?.toDomain()
            }

        override fun observeTransactionsByAccount(accountId: String): Flow<List<Transaction>> =
            transactionDao.observeTransactionsByAccount(accountId).map { entities ->
                entities.map { it.toDomain() }
            }

        override suspend fun getTransaction(id: String): Transaction? = transactionDao.getTransaction(id)?.toDomain()

        override suspend fun saveTransaction(transaction: Transaction) {
            database.withTransaction {
                validateAccount(
                    accountId = transaction.accountId,
                    currencyCode = transaction.amount.currencyCode,
                )

                when (transaction.type) {
                    TransactionType.INCOME,
                    TransactionType.EXPENSE,
                    -> validateCategory(transaction)

                    TransactionType.TRANSFER ->
                        validateAccount(
                            accountId = requireNotNull(transaction.destinationAccountId),
                            currencyCode = transaction.amount.currencyCode,
                        )
                }

                val previous = transactionDao.getTransaction(transaction.id)?.toDomain()
                transactionDao.upsertTransaction(transaction.toEntity())
                validateBalances(previous, transaction)
            }
        }

        override suspend fun deleteTransaction(id: String) {
            database.withTransaction {
                val previous = transactionDao.getTransaction(id)?.toDomain()
                transactionDao.deleteTransaction(id)
                validateBalances(previous)
            }
        }

        private suspend fun validateBalances(vararg transactions: Transaction?) {
            val accountIds =
                transactions
                    .filterNotNull()
                    .flatMap {
                        listOfNotNull(it.accountId, it.destinationAccountId)
                    }.toSet()

            val calculateBalance = CalculateAccountBalanceUseCase()
            for (accountId in accountIds) {
                val account = requireNotNull(database.accountDao().getAccount(accountId)).toDomain()
                val history = transactionDao.getTransactionsByAccount(accountId).map { it.toDomain() }
                calculateBalance(account, history)
            }
        }

        private suspend fun validateAccount(
            accountId: String,
            currencyCode: String,
        ) {
            val account =
                requireNotNull(database.accountDao().getAccount(accountId)) {
                    "Account does not exist."
                }

            require(!account.isArchived) {
                "Account is archived."
            }

            require(account.currencyCode == currencyCode) {
                "Transaction currency must match account currency."
            }
        }

        private suspend fun validateCategory(transaction: Transaction) {
            val category =
                requireNotNull(
                    database.categoryDao().getCategory(
                        requireNotNull(transaction.categoryId),
                    ),
                ) {
                    "Category does not exist."
                }

            require(!category.isArchived) {
                "Category is archived."
            }

            require(category.type == transaction.type.name) {
                "Category type must match transaction type."
            }
        }
    }
