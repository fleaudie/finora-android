package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth
import java.time.ZoneId

class GenerateAnalyticsCsvUseCaseTest {
    private val useCase = GenerateAnalyticsCsvUseCase()
    private val calculateAnalytics = CalculateAnalyticsUseCase()

    private val period =
        AnalyticsPeriod.forMonth(
            yearMonth = YearMonth.of(2026, 12),
            zoneId = ZoneId.of("UTC"),
        )

    @Test
    fun `report contains CSV header`() {
        val csv = generateReport()

        assertTrue(
            csv.startsWith(
                """"Section","Item","Period Start"""",
            ),
        )
    }

    @Test
    fun `report contains financial summary`() {
        val csv = generateReport()

        assertTrue(
            csv.contains(""""Summary","Income""""),
        )
        assertTrue(
            csv.contains(""""Summary","Expenses""""),
        )
        assertTrue(
            csv.contains(""""Summary","Net Cash Flow""""),
        )
        assertTrue(
            csv.contains(""""Summary","Savings Rate""""),
        )
    }

    @Test
    fun `report contains selected period and currency`() {
        val csv = generateReport()

        assertTrue(
            csv.contains(
                """"2026-12-01","2026-12-31","TRY"""",
            ),
        )
    }

    @Test
    fun `money uses major currency units`() {
        val csv = generateReport()

        assertTrue(csv.contains(""""1000.00""""))
        assertTrue(csv.contains(""""250.00""""))
        assertTrue(csv.contains(""""750.00""""))
    }

    @Test
    fun `savings rate preserves decimal precision`() {
        val csv = generateReport()

        assertTrue(csv.contains(""""75.00""""))
    }

    @Test
    fun `report contains monthly trends`() {
        val csv = generateReport()

        assertTrue(
            csv.contains(""""Monthly Trends","Income""""),
        )

        assertTrue(
            csv.contains(
                """"2026-07-01","2026-07-31"""",
            ),
        )
    }

    @Test
    fun `report contains period comparison`() {
        val csv = generateReport()

        assertTrue(
            csv.contains(
                """"Period Comparison","Income"""",
            ),
        )

        assertTrue(
            csv.contains(
                """"Comparison Metadata","Previous Period"""",
            ),
        )
    }

    @Test
    fun `category name preserves commas and quotes`() {
        val csv =
            generateReport(
                categories =
                    listOf(
                        category(
                            """Food, "Drinks"""",
                        ),
                    ),
            )

        val expected =
            """"Food, ""Drinks""""""

        assertTrue(csv.contains(expected))
    }

    @Test
    fun `category formula is sanitized`() {
        val csv =
            generateReport(
                categories =
                    listOf(
                        category("=1+1"),
                    ),
            )

        assertTrue(
            csv.contains(""""'=1+1""""),
        )

        assertFalse(
            csv.contains(""""=1+1""""),
        )
    }

    @Test
    fun `category formula with leading whitespace is sanitized`() {
        val csv =
            generateReport(
                categories =
                    listOf(
                        category("  =1+1"),
                    ),
            )

        assertTrue(
            csv.contains(""""'  =1+1""""),
        )
    }

    @Test
    fun `negative financial values remain numeric`() {
        val csv =
            generateReport(
                transactions =
                    listOf(
                        AnalyticsTestFixtures.transaction(
                            id = "expense-1",
                            type = TransactionType.EXPENSE,
                            amount = 25_000L,
                        ),
                    ),
            )

        assertTrue(
            csv.contains(""""-250.00""""),
        )

        assertFalse(
            csv.contains(""""'-250.00""""),
        )
    }

    @Test
    fun `report preserves Turkish characters`() {
        val csv =
            generateReport(
                categories =
                    listOf(
                        category("Yiyecek ve İçecek"),
                    ),
            )

        assertTrue(
            csv.contains(""""Yiyecek ve İçecek""""),
        )
    }

    @Test
    fun `report uses CRLF line endings`() {
        val csv = generateReport()

        assertTrue(csv.endsWith("\r\n"))

        assertFalse(
            csv.replace("\r\n", "").contains('\n'),
        )
    }

    @Test
    fun `report does not mix currencies`() {
        val csv =
            generateReport(
                transactions =
                    defaultTransactions() +
                        AnalyticsTestFixtures.transaction(
                            id = "usd-1",
                            type = TransactionType.INCOME,
                            amount = 90_000L,
                            currencyCode = "USD",
                        ),
            )

        assertFalse(csv.contains(""""USD""""))
        assertFalse(csv.contains(""""900.00""""))
    }

    private fun generateReport(
        transactions: List<Transaction> =
            defaultTransactions(),
        categories: List<Category> = emptyList(),
    ): String {
        val data =
            calculateAnalytics(
                transactions = transactions,
                categories = categories,
                period = period,
            )

        val analytics =
            data.currencyAnalytics.first {
                it.currencyCode == "TRY"
            }

        return useCase(
            period = period,
            analytics = analytics,
        )
    }

    private fun defaultTransactions(): List<Transaction> =
        listOf(
            AnalyticsTestFixtures.transaction(
                id = "income-1",
                type = TransactionType.INCOME,
                amount = 100_000L,
                categoryId = "income-category",
            ),
            AnalyticsTestFixtures.transaction(
                id = "expense-1",
                type = TransactionType.EXPENSE,
                amount = 25_000L,
                categoryId = "category-1",
            ),
        )

    private fun category(name: String): Category =
        Category(
            id = "category-1",
            name = name,
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.entries.first(),
            color = CategoryColor.entries.first(),
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )
}
