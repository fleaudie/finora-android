package com.fleaudie.finora.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TransactionTest {
    private val income =
        Transaction(
            id = "transaction-1",
            type = TransactionType.INCOME,
            amount = Money(100_000L, "TRY"),
            accountId = "account-1",
            categoryId = "category-1",
            occurredAt = 1_000L,
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )

    private val transfer =
        income.copy(
            type = TransactionType.TRANSFER,
            categoryId = null,
            destinationAccountId = "account-2",
        )

    @Test
    fun `income transaction is created correctly`() {
        assertEquals(TransactionType.INCOME, income.type)
        assertEquals(Money(100_000L, "TRY"), income.amount)
        assertEquals("category-1", income.categoryId)
        assertNull(income.destinationAccountId)
    }

    @Test
    fun `expense transaction is created correctly`() {
        val expense =
            income.copy(type = TransactionType.EXPENSE)

        assertEquals(TransactionType.EXPENSE, expense.type)
    }

    @Test
    fun `transfer transaction is created correctly`() {
        assertEquals(TransactionType.TRANSFER, transfer.type)
        assertEquals("account-2", transfer.destinationAccountId)
        assertNull(transfer.categoryId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `transaction rejects blank id`() {
        income.copy(id = "")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `transaction rejects blank account id`() {
        income.copy(accountId = " ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `transaction rejects zero amount`() {
        income.copy(amount = Money(0L, "TRY"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `transaction rejects negative amount`() {
        income.copy(amount = Money(-100L, "TRY"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `income requires category`() {
        income.copy(categoryId = null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `expense requires category`() {
        income.copy(
            type = TransactionType.EXPENSE,
            categoryId = null,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `income rejects destination account`() {
        income.copy(destinationAccountId = "account-2")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `transfer requires destination account`() {
        transfer.copy(destinationAccountId = null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `transfer rejects same account`() {
        transfer.copy(destinationAccountId = transfer.accountId)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `transfer rejects category`() {
        transfer.copy(categoryId = "category-1")
    }
}
