package com.fleaudie.finora.testing

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeAccountRepository : AccountRepository {
    private val accounts =
        MutableStateFlow<List<Account>>(emptyList())

    var shouldFailWrites = false

    override fun observeAccounts(): Flow<List<Account>> = accounts

    override fun observeAccount(id: String): Flow<Account?> =
        accounts.map { items ->
            items.find { it.id == id }
        }

    override suspend fun getAccount(id: String): Account? = accounts.value.find { it.id == id }

    override suspend fun saveAccount(account: Account) {
        check(!shouldFailWrites)

        accounts.update { items ->
            items.filterNot { it.id == account.id } + account
        }
    }

    override suspend fun archiveAccount(
        id: String,
        updatedAt: Long,
    ) {
        updateArchiveStatus(id, true, updatedAt)
    }

    override suspend fun restoreAccount(
        id: String,
        updatedAt: Long,
    ) {
        updateArchiveStatus(id, false, updatedAt)
    }

    private fun updateArchiveStatus(
        id: String,
        isArchived: Boolean,
        updatedAt: Long,
    ) {
        check(!shouldFailWrites)

        accounts.update { items ->
            items.map { account ->
                if (account.id == id) {
                    account.copy(
                        isArchived = isArchived,
                        updatedAt = updatedAt,
                    )
                } else {
                    account
                }
            }
        }
    }
}
