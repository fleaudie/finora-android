package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.BudgetStatus
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

class CalculateBudgetProgressUseCaseTest {
    private val useCase = CalculateBudgetProgressUseCase()

    private val month = YearMonth.of(2026, 12)
    private val zoneId = ZoneId.of("UTC")

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = "food",
            month = month,
            amount = Money(10_000L, "TRY"),
        )

    @Test
    fun `no transactions results in zero spending`() {
        assertProgress(
            transactions = emptyList(),
            expectedSpent = 0L,
            expectedRemaining = 10_000L,
            expectedPercentage = 0.0,
            expectedStatus = BudgetStatus.NORMAL,
        )
    }

    @Test
    fun `spending half of budget results in normal status`() {
        assertProgress(
            transactions = listOf(transaction(amount = 5_000L)),
            expectedSpent = 5_000L,
            expectedRemaining = 5_000L,
            expectedPercentage = 50.0,
            expectedStatus = BudgetStatus.NORMAL,
        )
    }

    @Test
    fun `spending below warning threshold remains normal`() {
        assertProgress(
            transactions = listOf(transaction(amount = 7_999L)),
            expectedSpent = 7_999L,
            expectedRemaining = 2_001L,
            expectedPercentage = 79.99,
            expectedStatus = BudgetStatus.NORMAL,
        )
    }

    @Test
    fun `spending exactly eighty percent results in warning`() {
        assertProgress(
            transactions = listOf(transaction(amount = 8_000L)),
            expectedSpent = 8_000L,
            expectedRemaining = 2_000L,
            expectedPercentage = 80.0,
            expectedStatus = BudgetStatus.WARNING,
        )
    }

    @Test
    fun `spending below full budget remains warning`() {
        assertProgress(
            transactions = listOf(transaction(amount = 9_999L)),
            expectedSpent = 9_999L,
            expectedRemaining = 1L,
            expectedPercentage = 99.99,
            expectedStatus = BudgetStatus.WARNING,
        )
    }

    @Test
    fun `spending full budget results in limit reached`() {
        assertProgress(
            transactions = listOf(transaction(amount = 10_000L)),
            expectedSpent = 10_000L,
            expectedRemaining = 0L,
            expectedPercentage = 100.0,
            expectedStatus = BudgetStatus.LIMIT_REACHED,
        )
    }

    @Test
    fun `spending above budget results in exceeded status`() {
        assertProgress(
            transactions = listOf(transaction(amount = 12_500L)),
            expectedSpent = 12_500L,
            expectedRemaining = -2_500L,
            expectedPercentage = 125.0,
            expectedStatus = BudgetStatus.EXCEEDED,
        )
    }

    @Test
    fun `multiple matching expenses are summed`() {
        assertProgress(
            transactions =
                listOf(
                    transaction(id = "transaction-1", amount = 2_000L),
                    transaction(id = "transaction-2", amount = 3_000L),
                    transaction(id = "transaction-3", amount = 1_000L),
                ),
            expectedSpent = 6_000L,
            expectedRemaining = 4_000L,
            expectedPercentage = 60.0,
            expectedStatus = BudgetStatus.NORMAL,
        )
    }

    @Test
    fun `expenses from other categories are ignored`() {
        assertIgnored(
            transaction(categoryId = "transport"),
        )
    }

    @Test
    fun `expenses in other currencies are ignored`() {
        assertIgnored(
            transaction(currencyCode = "USD"),
        )
    }

    @Test
    fun `income transactions are ignored`() {
        assertIgnored(
            transaction(type = TransactionType.INCOME),
        )
    }

    @Test
    fun `transfer transactions are ignored`() {
        assertIgnored(
            transaction(type = TransactionType.TRANSFER),
        )
    }

    @Test
    fun `expenses from previous month are ignored`() {
        assertIgnored(
            transaction(
                occurredAt =
                    Instant
                        .parse("2026-11-30T23:59:59.999Z")
                        .toEpochMilli(),
            ),
        )
    }

    @Test
    fun `expense at month start is included`() {
        assertProgress(
            transactions =
                listOf(
                    transaction(
                        amount = 2_000L,
                        occurredAt =
                            Instant
                                .parse("2026-12-01T00:00:00Z")
                                .toEpochMilli(),
                    ),
                ),
            expectedSpent = 2_000L,
            expectedRemaining = 8_000L,
            expectedPercentage = 20.0,
            expectedStatus = BudgetStatus.NORMAL,
        )
    }

    @Test
    fun `expense at next month start is excluded`() {
        assertIgnored(
            transaction(
                occurredAt =
                    Instant
                        .parse("2027-01-01T00:00:00Z")
                        .toEpochMilli(),
            ),
        )
    }

    @Test
    fun `month boundaries respect selected time zone`() {
        val result =
            useCase(
                budget = budget,
                transactions =
                    listOf(
                        transaction(
                            amount = 2_000L,
                            occurredAt =
                                Instant
                                    .parse("2026-11-30T22:00:00Z")
                                    .toEpochMilli(),
                        ),
                    ),
                zoneId = ZoneId.of("Europe/Istanbul"),
            )

        assertEquals(Money(2_000L, "TRY"), result.spentAmount)
        assertEquals(Money(8_000L, "TRY"), result.remainingAmount)
        assertEquals(BudgetStatus.NORMAL, result.status)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `zero budget amount is rejected`() {
        useCase(
            budget = budget.copy(amount = Money(0L, "TRY")),
            transactions = emptyList(),
            zoneId = zoneId,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `negative budget amount is rejected`() {
        useCase(
            budget = budget.copy(amount = Money(-100L, "TRY")),
            transactions = emptyList(),
            zoneId = zoneId,
        )
    }

    @Test
    fun `spending overflow preserves status and representable remaining amount`() {
        val result =
            useCase(
                budget = budget,
                transactions =
                    listOf(
                        transaction(
                            id = "transaction-1",
                            amount = Long.MAX_VALUE,
                        ),
                        transaction(
                            id = "transaction-2",
                            amount = 1L,
                        ),
                    ),
                zoneId = zoneId,
            )
        assertNull(result.spentAmount)
        assertEquals(Money(Long.MIN_VALUE + 10_000L, "TRY"), result.remainingAmount)
        assertEquals(BudgetStatus.EXCEEDED, result.status)
    }

    private fun assertIgnored(transaction: Transaction) {
        assertProgress(
            transactions = listOf(transaction),
            expectedSpent = 0L,
            expectedRemaining = 10_000L,
            expectedPercentage = 0.0,
            expectedStatus = BudgetStatus.NORMAL,
        )
    }

    private fun assertProgress(
        transactions: List<Transaction>,
        expectedSpent: Long,
        expectedRemaining: Long,
        expectedPercentage: Double,
        expectedStatus: BudgetStatus,
    ) {
        val result =
            useCase(
                budget = budget,
                transactions = transactions,
                zoneId = zoneId,
            )

        assertEquals(budget, result.budget)
        assertEquals(
            Money(expectedSpent, "TRY"),
            result.spentAmount,
        )
        assertEquals(
            Money(expectedRemaining, "TRY"),
            result.remainingAmount,
        )
        assertEquals(
            expectedPercentage,
            result.usagePercentage,
            0.000001,
        )
        assertEquals(expectedStatus, result.status)
    }

    private fun transaction(
        id: String = "transaction-1",
        amount: Long = 1_000L,
        currencyCode: String = "TRY",
        categoryId: String = "food",
        type: TransactionType = TransactionType.EXPENSE,
        occurredAt: Long =
            Instant.parse("2026-12-15T12:00:00Z").toEpochMilli(),
    ): Transaction =
        Transaction(
            id = id,
            type = type,
            amount = Money(amount, currencyCode),
            accountId = "account-1",
            categoryId =
                if (type == TransactionType.TRANSFER) {
                    null
                } else {
                    categoryId
                },
            destinationAccountId =
                if (type == TransactionType.TRANSFER) {
                    "account-2"
                } else {
                    null
                },
            note = "",
            occurredAt = occurredAt,
            createdAt = occurredAt,
            updatedAt = occurredAt,
        )
}
