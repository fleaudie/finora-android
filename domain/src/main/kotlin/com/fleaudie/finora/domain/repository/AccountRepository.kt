package com.fleaudie.finora.domain.repository

import com.fleaudie.finora.core.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAccounts(): Flow<List<Account>>

    fun observeAccount(id: String): Flow<Account?>

    suspend fun getAccount(id: String): Account?

    suspend fun saveAccount(account: Account)

    suspend fun archiveAccount(
        id: String,
        updatedAt: Long,
    )

    suspend fun restoreAccount(
        id: String,
        updatedAt: Long,
    )
}
