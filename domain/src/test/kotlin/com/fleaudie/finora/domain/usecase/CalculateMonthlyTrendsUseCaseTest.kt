package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.AnalyticsTestFixtures.transaction
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth
import java.time.ZoneId

class CalculateMonthlyTrendsUseCaseTest {
    private val useCase = CalculateMonthlyTrendsUseCase()
    private val zoneId = ZoneId.of("UTC")
    private val endMonth = YearMonth.of(2026, 12)

    @Test
    fun `returns six months by default`() {
        val result =
            useCase(
                transactions = emptyList(),
                currencyCode = "TRY",
                endMonth = endMonth,
                zoneId = zoneId,
            )

        assertEquals(6, result.size)
        assertEquals(YearMonth.of(2026, 7), result.first().month)
        assertEquals(endMonth, result.last().month)
    }

    @Test
    fun `includes months without transactions`() {
        val result =
            useCase(
                transactions = listOf(transaction("1")),
                currencyCode = "TRY",
                endMonth = endMonth,
                zoneId = zoneId,
            )

        assertEquals(Money(0L, "TRY"), result.first().summary.totalExpense)
        assertEquals(Money(10_000L, "TRY"), result.last().summary.totalExpense)
    }

    @Test
    fun `groups transactions by calendar month`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("nov", date = "2026-11-10T12:00:00Z"),
                        transaction("dec", date = "2026-12-10T12:00:00Z"),
                    ),
                currencyCode = "TRY",
                endMonth = endMonth,
                zoneId = zoneId,
                monthCount = 2,
            )

        assertEquals(Money(10_000L, "TRY"), result[0].summary.totalExpense)
        assertEquals(Money(10_000L, "TRY"), result[1].summary.totalExpense)
    }

    @Test
    fun `supports year boundaries`() {
        val result =
            useCase(
                transactions = emptyList(),
                currencyCode = "TRY",
                endMonth = YearMonth.of(2027, 1),
                zoneId = zoneId,
                monthCount = 3,
            )

        assertEquals(
            listOf(
                YearMonth.of(2026, 11),
                YearMonth.of(2026, 12),
                YearMonth.of(2027, 1),
            ),
            result.map { it.month },
        )
    }

    @Test
    fun `uses selected timezone for month grouping`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction(
                            id = "boundary",
                            date = "2026-11-30T22:30:00Z",
                        ),
                    ),
                currencyCode = "TRY",
                endMonth = endMonth,
                zoneId = ZoneId.of("Europe/Istanbul"),
                monthCount = 2,
            )

        assertEquals(Money(0L, "TRY"), result[0].summary.totalExpense)
        assertEquals(Money(10_000L, "TRY"), result[1].summary.totalExpense)
    }

    @Test
    fun `excludes transfers and other currencies`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("expense"),
                        transaction("usd", currencyCode = "USD"),
                        transaction("transfer", type = TransactionType.TRANSFER),
                    ),
                currencyCode = "TRY",
                endMonth = endMonth,
                zoneId = zoneId,
                monthCount = 1,
            )

        assertEquals(Money(10_000L, "TRY"), result.single().summary.totalExpense)
    }

    @Test
    fun `excludes months outside requested trend range`() {
        val result =
            useCase(
                transactions =
                    listOf(
                        transaction("old", date = "2026-06-10T12:00:00Z"),
                        transaction("future", date = "2027-01-10T12:00:00Z"),
                    ),
                currencyCode = "TRY",
                endMonth = endMonth,
                zoneId = zoneId,
            )

        result.forEach {
            assertEquals(Money(0L, "TRY"), it.summary.totalExpense)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid month count`() {
        useCase(
            transactions = emptyList(),
            currencyCode = "TRY",
            endMonth = endMonth,
            zoneId = zoneId,
            monthCount = 13,
        )
    }
}
