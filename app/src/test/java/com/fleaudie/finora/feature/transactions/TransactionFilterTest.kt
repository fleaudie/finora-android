package com.fleaudie.finora.feature.transactions

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionFilterTest {
    private val income =
        Transaction(
            id = "transaction-1",
            type = TransactionType.INCOME,
            amount = Money(50_000L, "TRY"),
            accountId = "account-1",
            categoryId = "category-1",
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    private val transfer =
        income.copy(
            id = "transaction-2",
            type = TransactionType.TRANSFER,
            categoryId = null,
            destinationAccountId = "account-2",
        )

    @Test
    fun `empty filter matches all transactions`() {
        assertTrue(TransactionFilter().matches(income))
        assertTrue(TransactionFilter().matches(transfer))
    }

    @Test
    fun `filters by transaction type`() {
        val filter =
            TransactionFilter(type = TransactionType.INCOME)

        assertTrue(filter.matches(income))
        assertFalse(filter.matches(transfer))
    }

    @Test
    fun `filters by source account`() {
        val filter =
            TransactionFilter(accountId = "account-1")

        assertTrue(filter.matches(income))
        assertTrue(filter.matches(transfer))
    }

    @Test
    fun `filters by destination account`() {
        val filter =
            TransactionFilter(accountId = "account-2")

        assertFalse(filter.matches(income))
        assertTrue(filter.matches(transfer))
    }

    @Test
    fun `filters by category`() {
        val filter =
            TransactionFilter(categoryId = "category-1")

        assertTrue(filter.matches(income))
        assertFalse(filter.matches(transfer))
    }

    @Test
    fun `includes start of date range`() {
        val filter =
            TransactionFilter(fromInclusive = 2000L)

        assertTrue(filter.matches(income))
    }

    @Test
    fun `excludes end of date range`() {
        val filter =
            TransactionFilter(untilExclusive = 2000L)

        assertFalse(filter.matches(income))
    }

    @Test
    fun `combines multiple filters`() {
        val filter =
            TransactionFilter(
                type = TransactionType.INCOME,
                accountId = "account-1",
                categoryId = "category-1",
                fromInclusive = 1000L,
                untilExclusive = 3000L,
            )

        assertTrue(filter.matches(income))
        assertFalse(filter.matches(transfer))
    }

    @Test
    fun `detects active filter`() {
        assertFalse(TransactionFilter().isActive)

        assertTrue(
            TransactionFilter(
                type = TransactionType.EXPENSE,
            ).isActive,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid date range`() {
        TransactionFilter(
            fromInclusive = 3000L,
            untilExclusive = 1000L,
        )
    }
}
