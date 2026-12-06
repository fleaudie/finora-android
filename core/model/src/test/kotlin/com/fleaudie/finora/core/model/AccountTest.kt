package com.fleaudie.finora.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AccountTest {
    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )

    @Test
    fun `account is created with correct opening balance`() {
        assertEquals(
            Money(100_000L, "TRY"),
            account.openingBalance,
        )
    }

    @Test
    fun `account is active by default`() {
        assertFalse(account.isArchived)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `account rejects blank name`() {
        account.copy(name = " ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `account rejects blank id`() {
        account.copy(id = "")
    }

    @Test
    fun `account supports negative opening balance`() {
        val creditAccount =
            account.copy(
                type = AccountType.CREDIT_CARD,
                openingBalance = Money(-50_000L, "TRY"),
            )

        assertEquals(
            -50_000L,
            creditAccount.openingBalance.amountInMinorUnits,
        )
    }
}
