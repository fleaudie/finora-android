package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.math.BigDecimal

class CalculateCashFlowUseCaseTest {
    private val useCase = CalculateCashFlowUseCase()

    @Test
    fun `returns zero amounts for empty transactions`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions = emptyList(),
            )

        assertEquals(Money(0L, "TRY"), result.totalIncome)
        assertEquals(Money(0L, "TRY"), result.totalExpense)
        assertEquals(Money(0L, "TRY"), result.netCashFlow)
        assertNull(result.savingsRate)
    }

    @Test
    fun `calculates income expense net cash flow and savings rate`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("income", TransactionType.INCOME, 80_000L),
                        transaction("expense", TransactionType.EXPENSE, 30_000L),
                    ),
            )

        assertEquals(Money(80_000L, "TRY"), result.totalIncome)
        assertEquals(Money(30_000L, "TRY"), result.totalExpense)
        assertEquals(Money(50_000L, "TRY"), result.netCashFlow)
        assertEquals(BigDecimal("62.50"), result.savingsRate)
    }

    @Test
    fun `excludes transfers from cash flow`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("income", TransactionType.INCOME, 10_000L),
                        transaction("transfer", TransactionType.TRANSFER, 5_000L),
                    ),
            )

        assertEquals(Money(10_000L, "TRY"), result.totalIncome)
        assertEquals(Money(0L, "TRY"), result.totalExpense)
        assertEquals(BigDecimal("100.00"), result.savingsRate)
    }

    @Test
    fun `excludes transactions in other currencies`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("try", TransactionType.INCOME, 10_000L),
                        transaction(
                            id = "usd",
                            type = TransactionType.INCOME,
                            amount = 20_000L,
                            currencyCode = "USD",
                        ),
                    ),
            )

        assertEquals(Money(10_000L, "TRY"), result.totalIncome)
    }

    @Test
    fun `preserves negative cash flow and savings rate`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("income", TransactionType.INCOME, 10_000L),
                        transaction("expense", TransactionType.EXPENSE, 30_000L),
                    ),
            )

        assertEquals(Money(-20_000L, "TRY"), result.netCashFlow)
        assertEquals(BigDecimal("-200.00"), result.savingsRate)
    }

    @Test
    fun `returns unavailable savings rate when income is zero`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("expense", TransactionType.EXPENSE, 5_000L),
                    ),
            )

        assertEquals(Money(-5_000L, "TRY"), result.netCashFlow)
        assertNull(result.savingsRate)
    }

    @Test
    fun `rounds savings rate to two decimal places`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("income", TransactionType.INCOME, 3L),
                        transaction("expense", TransactionType.EXPENSE, 1L),
                    ),
            )

        assertEquals(BigDecimal("66.67"), result.savingsRate)
    }

    @Test
    fun `returns zero savings rate when income equals expense`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("income", TransactionType.INCOME, 5_000L),
                        transaction("expense", TransactionType.EXPENSE, 5_000L),
                    ),
            )

        assertEquals(Money(0L, "TRY"), result.netCashFlow)
        assertEquals(BigDecimal("0.00"), result.savingsRate)
    }

    @Test
    fun `handles income overflow without losing representable net cash flow`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("income-1", TransactionType.INCOME, Long.MAX_VALUE),
                        transaction("income-2", TransactionType.INCOME, 10L),
                        transaction("expense", TransactionType.EXPENSE, Long.MAX_VALUE),
                    ),
            )

        assertNull(result.totalIncome)
        assertEquals(Money(Long.MAX_VALUE, "TRY"), result.totalExpense)
        assertEquals(Money(10L, "TRY"), result.netCashFlow)
        assertEquals(BigDecimal("0.00"), result.savingsRate)
    }

    @Test
    fun `handles expense and net cash flow overflow`() {
        val result =
            useCase(
                currencyCode = "TRY",
                transactions =
                    listOf(
                        transaction("expense-1", TransactionType.EXPENSE, Long.MAX_VALUE),
                        transaction("expense-2", TransactionType.EXPENSE, 2L),
                    ),
            )

        assertEquals(Money(0L, "TRY"), result.totalIncome)
        assertNull(result.totalExpense)
        assertNull(result.netCashFlow)
        assertNull(result.savingsRate)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid currency code`() {
        useCase(
            currencyCode = "try",
            transactions = emptyList(),
        )
    }

    private fun transaction(
        id: String,
        type: TransactionType,
        amount: Long,
        currencyCode: String = "TRY",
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
                    "category-1"
                },
            destinationAccountId =
                if (type == TransactionType.TRANSFER) {
                    "account-2"
                } else {
                    null
                },
            occurredAt = 1_500L,
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )
}
