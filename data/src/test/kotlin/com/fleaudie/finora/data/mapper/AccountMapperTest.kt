package com.fleaudie.finora.data.mapper

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.data.local.entity.AccountEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class AccountMapperTest {
    private val account =
        Account(
            id = "account-1",
            name = "Savings",
            type = AccountType.SAVINGS,
            openingBalance = Money(250_000L, "TRY"),
            createdAt = 1_000L,
            updatedAt = 2_000L,
            isArchived = true,
        )

    private val entity =
        AccountEntity(
            id = "account-1",
            name = "Savings",
            type = "SAVINGS",
            openingBalanceMinorUnits = 250_000L,
            currencyCode = "TRY",
            createdAt = 1_000L,
            updatedAt = 2_000L,
            isArchived = true,
        )

    @Test
    fun `domain model maps to entity correctly`() {
        assertEquals(entity, account.toEntity())
    }

    @Test
    fun `entity maps to domain model correctly`() {
        assertEquals(account, entity.toDomain())
    }

    @Test
    fun `round trip mapping preserves account data`() {
        assertEquals(
            account,
            account.toEntity().toDomain(),
        )
    }

    @Test
    fun `mapping preserves negative opening balance`() {
        val negativeAccount =
            account.copy(
                openingBalance = Money(-50_000L, "TRY"),
            )

        assertEquals(
            negativeAccount,
            negativeAccount.toEntity().toDomain(),
        )
    }
}
