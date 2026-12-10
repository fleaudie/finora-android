package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.AnalyticsTestFixtures.transaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth
import java.time.ZoneId

class CalculateAnalyticsUseCaseTest {
    private val useCase = CalculateAnalyticsUseCase()

    private val period =
        AnalyticsPeriod.forMonth(
            yearMonth = YearMonth.of(2026, 12),
            zoneId = ZoneId.of("UTC"),
        )

    @Test
    fun `returns empty analytics without transactions`() {
        val result =
            useCase(
                transactions = emptyList(),
                categories = emptyList(),
                period = period,
            )

        assertEquals(period, result.period)
        assertTrue(result.currencyAnalytics.isEmpty())
    }

    @Test
    fun `calculates complete analytics for selected currency`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "income",
                            type = TransactionType.INCOME,
                            amount = 50_000L,
                        ),
                        transaction("expense", amount = 20_000L),
                    ),
                categories = emptyList(),
                period = period,
            ).currencyAnalytics.single()

        assertEquals("TRY", result.currencyCode)
        assertEquals(Money(50_000L, "TRY"), result.summary.totalIncome)
        assertEquals(Money(20_000L, "TRY"), result.summary.totalExpense)
        assertEquals(Money(30_000L, "TRY"), result.summary.netCashFlow)
        assertEquals(BigDecimal("60.00"), result.summary.savingsRate)
        assertEquals(1, result.incomeBreakdown.size)
        assertEquals(1, result.expenseBreakdown.size)
        assertEquals(6, result.monthlyTrends.size)
    }

    @Test
    fun `keeps currencies independent`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("try", amount = 10_000L),
                        transaction(
                            id = "usd",
                            amount = 20_000L,
                            currencyCode = "USD",
                        ),
                    ),
                categories = emptyList(),
                period = period,
            ).currencyAnalytics

        assertEquals(listOf("TRY", "USD"), result.map { it.currencyCode })
        assertEquals(Money(10_000L, "TRY"), result[0].summary.totalExpense)
        assertEquals(Money(20_000L, "USD"), result[1].summary.totalExpense)
    }

    @Test
    fun `does not create analytics for transfer only currency`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "transfer",
                            type = TransactionType.TRANSFER,
                        ),
                    ),
                categories = emptyList(),
                period = period,
            )

        assertTrue(result.currencyAnalytics.isEmpty())
    }

    @Test
    fun `filters summary but preserves historical comparison`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "previous",
                            amount = 5_000L,
                            date = "2026-11-10T12:00:00Z",
                        ),
                        transaction("current", amount = 10_000L),
                    ),
                categories = emptyList(),
                period = period,
            ).currencyAnalytics.single()

        assertEquals(Money(10_000L, "TRY"), result.summary.totalExpense)
        assertEquals(
            Money(10_000L, "TRY"),
            result.expenseBreakdown.single().totalAmount,
        )
        assertEquals(
            Money(5_000L, "TRY"),
            result.periodComparison.expense.previousAmount,
        )
        assertEquals(
            BigDecimal("100.00"),
            result.periodComparison.expense.percentageChange,
        )
    }

    @Test
    fun `preserves currency without current period transactions`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "previous",
                            date = "2026-11-10T12:00:00Z",
                        ),
                    ),
                categories = emptyList(),
                period = period,
            ).currencyAnalytics.single()

        assertEquals(Money(0L, "TRY"), result.summary.totalExpense)
        assertTrue(result.expenseBreakdown.isEmpty())
        assertEquals(
            Money(10_000L, "TRY"),
            result.periodComparison.expense.previousAmount,
        )
    }
}
