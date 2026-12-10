package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.AnalyticsTestFixtures.transaction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal
import java.time.YearMonth
import java.time.ZoneId

class CalculatePeriodComparisonUseCaseTest {
    private val useCase = CalculatePeriodComparisonUseCase()

    private val period =
        AnalyticsPeriod.forMonth(
            yearMonth = YearMonth.of(2026, 12),
            zoneId = ZoneId.of("UTC"),
        )

    @Test
    fun `calculates positive income change`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "previous",
                            type = TransactionType.INCOME,
                            amount = 10_000L,
                            date = "2026-11-10T12:00:00Z",
                        ),
                        transaction(
                            id = "current",
                            type = TransactionType.INCOME,
                            amount = 15_000L,
                        ),
                    ),
                currencyCode = "TRY",
                period = period,
            )

        assertEquals(Money(5_000L, "TRY"), result.income.absoluteChange)
        assertEquals(BigDecimal("50.00"), result.income.percentageChange)
    }

    @Test
    fun `calculates expense reduction`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "previous",
                            amount = 10_000L,
                            date = "2026-11-10T12:00:00Z",
                        ),
                        transaction("current", amount = 5_000L),
                    ),
                currencyCode = "TRY",
                period = period,
            )

        assertEquals(Money(-5_000L, "TRY"), result.expense.absoluteChange)
        assertEquals(BigDecimal("-50.00"), result.expense.percentageChange)
    }

    @Test
    fun `handles improving negative net cash flow`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "previous",
                            amount = 10_000L,
                            date = "2026-11-10T12:00:00Z",
                        ),
                        transaction("current", amount = 5_000L),
                    ),
                currencyCode = "TRY",
                period = period,
            )

        assertEquals(Money(5_000L, "TRY"), result.netCashFlow.absoluteChange)
        assertEquals(BigDecimal("50.00"), result.netCashFlow.percentageChange)
    }

    @Test
    fun `returns unavailable percentage for zero previous amount`() {
        val result =
            useCase(
                transactions = listOf(transaction("current")),
                currencyCode = "TRY",
                period = period,
            )

        assertEquals(Money(10_000L, "TRY"), result.expense.absoluteChange)
        assertNull(result.expense.percentageChange)
    }

    @Test
    fun `calculates savings rate change in percentage points`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "previous-income",
                            type = TransactionType.INCOME,
                            amount = 10_000L,
                            date = "2026-11-10T12:00:00Z",
                        ),
                        transaction(
                            id = "previous-expense",
                            amount = 8_000L,
                            date = "2026-11-10T12:00:00Z",
                        ),
                        transaction(
                            id = "current-income",
                            type = TransactionType.INCOME,
                            amount = 10_000L,
                        ),
                        transaction("current-expense", amount = 7_000L),
                    ),
                currencyCode = "TRY",
                period = period,
            )

        assertEquals(BigDecimal("10.00"), result.savingsRateChange)
    }

    @Test
    fun `returns unavailable savings change without income`() {
        val result =
            useCase(
                transactions = listOf(transaction("expense")),
                currencyCode = "TRY",
                period = period,
            )

        assertNull(result.savingsRateChange)
    }

    @Test
    fun `respects period boundaries`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("start", date = "2026-12-01T00:00:00Z"),
                        transaction("end", date = "2027-01-01T00:00:00Z"),
                        transaction("previous", date = "2026-11-30T23:59:59Z"),
                    ),
                currencyCode = "TRY",
                period = period,
            )

        assertEquals(Money(10_000L, "TRY"), result.expense.currentAmount)
        assertEquals(Money(10_000L, "TRY"), result.expense.previousAmount)
        assertEquals(BigDecimal("0.00"), result.expense.percentageChange)
    }

    @Test
    fun `handles unavailable monetary results`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("1", amount = Long.MAX_VALUE),
                        transaction("2", amount = 1L),
                    ),
                currencyCode = "TRY",
                period = period,
            )

        assertNull(result.expense.currentAmount)
        assertNull(result.expense.absoluteChange)
        assertNull(result.expense.percentageChange)
    }
}
