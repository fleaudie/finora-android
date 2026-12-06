package com.fleaudie.finora.feature.accounts

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import junit.framework.TestCase.assertFalse
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AccountFormStateTest {
    @Test
    fun `valid form creates account`() {
        val form =
            AccountFormState(
                name = "Savings",
                type = AccountType.SAVINGS,
                currencyCode = "USD",
                openingBalance = "250.50",
            )

        val account = requireNotNull(form.toAccount())

        assertTrue(account.id.isNotBlank())
        assertEquals("Savings", account.name)
        assertEquals(AccountType.SAVINGS, account.type)
        assertEquals(Money(25050L, "USD"), account.openingBalance)
        assertFalse(account.isArchived)
    }

    @Test
    fun `blank name is rejected`() {
        val form = AccountFormState(name = "   ")

        assertNull(form.toAccount())
    }

    @Test
    fun `invalid balance is rejected`() {
        val form =
            AccountFormState(
                name = "Cash",
                openingBalance = "invalid",
            )

        assertNull(form.toAccount())
    }

    @Test
    fun `valid name is trimmed`() {
        val form = AccountFormState(name = "  Cash  ")

        assertEquals("Cash", form.toAccount()?.name)
    }

    @Test
    fun `account conversion preserves original values`() {
        val account =
            Account(
                id = "account-1",
                name = "Savings",
                type = AccountType.SAVINGS,
                openingBalance = Money(12550L, "USD"),
                createdAt = 1000L,
                updatedAt = 2000L,
                isArchived = true,
            )

        val form = account.toFormState()

        assertEquals(account, form.originalAccount)
        assertEquals("Savings", form.name)
        assertEquals("USD", form.currencyCode)
        assertEquals("125.50", form.openingBalance)

        val converted = form.toAccount()

        assertNotNull(converted)
        assertEquals(account.id, converted?.id)
        assertEquals(account.createdAt, converted?.createdAt)
        assertEquals(account.openingBalance, converted?.openingBalance)
        assertTrue(converted?.isArchived == true)
    }
}
