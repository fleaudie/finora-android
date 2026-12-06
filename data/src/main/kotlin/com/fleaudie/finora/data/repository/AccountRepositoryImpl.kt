package com.fleaudie.finora.data.repository

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.data.local.dao.AccountDao
import com.fleaudie.finora.data.mapper.toDomain
import com.fleaudie.finora.data.mapper.toEntity
import com.fleaudie.finora.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class AccountRepositoryImpl
    @Inject
    constructor(
        private val accountDao: AccountDao,
    ) : AccountRepository {
        override fun observeAccounts(): Flow<List<Account>> =
            accountDao.observeAccounts().map { entities ->
                entities.map { it.toDomain() }
            }

        override fun observeAccount(id: String): Flow<Account?> =
            accountDao.observeAccount(id).map { entity ->
                entity?.toDomain()
            }

        override suspend fun getAccount(id: String): Account? = accountDao.getAccount(id)?.toDomain()

        override suspend fun saveAccount(account: Account) {
            accountDao.upsertAccount(account.toEntity())
        }

        override suspend fun archiveAccount(
            id: String,
            updatedAt: Long,
        ) {
            accountDao.updateArchiveStatus(
                id = id,
                isArchived = true,
                updatedAt = updatedAt,
            )
        }

        override suspend fun restoreAccount(
            id: String,
            updatedAt: Long,
        ) {
            accountDao.updateArchiveStatus(
                id = id,
                isArchived = false,
                updatedAt = updatedAt,
            )
        }
    }
