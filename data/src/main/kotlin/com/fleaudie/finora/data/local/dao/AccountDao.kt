package com.fleaudie.finora.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.fleaudie.finora.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query(
        """
        SELECT * FROM accounts
        ORDER BY is_archived ASC, created_at DESC, id ASC
        """,
    )
    fun observeAccounts(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM accounts WHERE id = :id")
    fun observeAccount(id: String): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccount(id: String): AccountEntity?

    @Upsert
    suspend fun upsertAccount(account: AccountEntity)

    @Query(
        """
        UPDATE accounts
        SET is_archived = :isArchived,
            updated_at = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun updateArchiveStatus(
        id: String,
        isArchived: Boolean,
        updatedAt: Long,
    )
}
