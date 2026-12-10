package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.AnalyticsTestFixtures.transaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class CalculateCategoryBreakdownUseCaseTest {
    private val useCase = CalculateCategoryBreakdownUseCase()

    @Test
    fun `returns empty breakdown for empty transactions`() {
        val result =
            useCase(
                transactions = emptyList(),
                categories = emptyList(),
                currencyCode = "TRY",
                type = TransactionType.EXPENSE,
            )

        assertTrue(result.isEmpty())
    }

    @Test
    fun `groups transactions and calculates percentages`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("1", amount = 3_000L, categoryId = "food"),
                        transaction("2", amount = 2_000L, categoryId = "food"),
                        transaction("3", amount = 15_000L, categoryId = "rent"),
                    ),
                categories = emptyList(),
                currencyCode = "TRY",
                type = TransactionType.EXPENSE,
            )

        assertEquals(2, result.size)
        assertEquals("rent", result[0].categoryId)
        assertEquals(Money(15_000L, "TRY"), result[0].totalAmount)
        assertEquals(BigDecimal("75.00"), result[0].percentage)

        assertEquals("food", result[1].categoryId)
        assertEquals(Money(5_000L, "TRY"), result[1].totalAmount)
        assertEquals(BigDecimal("25.00"), result[1].percentage)
        assertEquals(2, result[1].transactionCount)
    }

    @Test
    fun `filters by transaction type and currency`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("expense"),
                        transaction("income", type = TransactionType.INCOME),
                        transaction("transfer", type = TransactionType.TRANSFER),
                        transaction("usd", currencyCode = "USD"),
                    ),
                categories = emptyList(),
                currencyCode = "TRY",
                type = TransactionType.EXPENSE,
            )

        assertEquals(1, result.size)
        assertEquals(1, result.single().transactionCount)
        assertEquals(BigDecimal("100.00"), result.single().percentage)
    }

    @Test
    fun `calculates income breakdown independently`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("expense"),
                        transaction(
                            id = "income",
                            type = TransactionType.INCOME,
                            amount = 50_000L,
                        ),
                    ),
                categories = emptyList(),
                currencyCode = "TRY",
                type = TransactionType.INCOME,
            )

        assertEquals(Money(50_000L, "TRY"), result.single().totalAmount)
    }

    @Test
    fun `preserves amounts when category metadata is missing`() {
        val result =
            useCase(
                transactions = listOf(transaction("1")),
                categories = emptyList(),
                currencyCode = "TRY",
                type = TransactionType.EXPENSE,
            ).single()

        assertNull(result.category)
        assertEquals("category-1", result.categoryId)
        assertEquals(Money(10_000L, "TRY"), result.totalAmount)
    }

    @Test
    fun `isolates category amount overflow`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("1", amount = Long.MAX_VALUE),
                        transaction("2", amount = 1L),
                        transaction("3", amount = 100L, categoryId = "other"),
                    ),
                categories = emptyList(),
                currencyCode = "TRY",
                type = TransactionType.EXPENSE,
            )

        assertEquals(2, result.size)
        assertNull(result[0].totalAmount)
        assertEquals(BigDecimal("100.00"), result[0].percentage)
        assertEquals(Money(100L, "TRY"), result[1].totalAmount)
    }

    @Test
    fun `sorts equal amounts by category identifier`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("1", categoryId = "b"),
                        transaction("2", categoryId = "a"),
                    ),
                categories = emptyList(),
                currencyCode = "TRY",
                type = TransactionType.EXPENSE,
            )

        assertEquals(listOf("a", "b"), result.map { it.categoryId })
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects transfer breakdown`() {
        useCase(
            transactions = emptyList(),
            categories = emptyList(),
            currencyCode = "TRY",
            type = TransactionType.TRANSFER,
        )
    }
}
