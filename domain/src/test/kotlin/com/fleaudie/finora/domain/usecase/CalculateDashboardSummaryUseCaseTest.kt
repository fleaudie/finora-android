package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountBalance
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.DashboardSummary
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateDashboardSummaryUseCaseTest {
    private val useCase = CalculateDashboardSummaryUseCase()

    @Test
    fun `returns empty summary without financial data`() {
        val result = calculate()

        assertTrue(result.currencySummaries.isEmpty())
        assertTrue(result.accountBalances.isEmpty())
        assertTrue(result.recentTransactions.isEmpty())
    }

    @Test
    fun `returns balance without counting opening balance as income`() {
        val result =
            calculate(
                balances = listOf(balance("account-1", 100_000L)),
            ).currencySummaries.single()

        assertEquals(Money(100_000L, "TRY"), result.totalBalance)
        assertEquals(Money(0L, "TRY"), result.monthlyIncome)
        assertEquals(Money(0L, "TRY"), result.monthlyExpense)
        assertEquals(Money(0L, "TRY"), result.netCashFlow)
    }

    @Test
    fun `aggregates account balances with same currency`() {
        val result =
            calculate(
                balances =
                    listOf(
                        balance("account-1", 100_000L),
                        balance("account-2", 50_000L),
                    ),
            ).currencySummaries.single()

        assertEquals(Money(150_000L, "TRY"), result.totalBalance)
    }

    @Test
    fun `keeps different currencies separate`() {
        val result =
            calculate(
                balances =
                    listOf(
                        balance("account-1", 100_000L),
                        balance("account-2", 50_000L, "USD"),
                    ),
                transactions =
                    listOf(
                        transaction("income-1", TransactionType.INCOME, 10_000L),
                        transaction(
                            id = "income-2",
                            type = TransactionType.INCOME,
                            amount = 5_000L,
                            currency = "USD",
                            accountId = "account-2",
                        ),
                    ),
            ).currencySummaries.associateBy { it.currencyCode }

        assertEquals(2, result.size)
        assertEquals(Money(100_000L, "TRY"), result["TRY"]?.totalBalance)
        assertEquals(Money(50_000L, "USD"), result["USD"]?.totalBalance)
        assertEquals(Money(10_000L, "TRY"), result["TRY"]?.monthlyIncome)
        assertEquals(Money(5_000L, "USD"), result["USD"]?.monthlyIncome)
    }

    @Test
    fun `calculates monthly income expense and net cash flow`() {
        val result =
            calculate(
                transactions =
                    listOf(
                        transaction("income", TransactionType.INCOME, 80_000L),
                        transaction("expense", TransactionType.EXPENSE, 30_000L),
                    ),
            ).currencySummaries.single()

        assertEquals(Money(80_000L, "TRY"), result.monthlyIncome)
        assertEquals(Money(30_000L, "TRY"), result.monthlyExpense)
        assertEquals(Money(50_000L, "TRY"), result.netCashFlow)
    }

    @Test
    fun `preserves negative net cash flow`() {
        val result =
            calculate(
                transactions =
                    listOf(
                        transaction("income", TransactionType.INCOME, 10_000L),
                        transaction("expense", TransactionType.EXPENSE, 30_000L),
                    ),
            ).currencySummaries.single()

        assertEquals(Money(-20_000L, "TRY"), result.netCashFlow)
    }

    @Test
    fun `excludes transfers from monthly cash flow`() {
        val result =
            calculate(
                balances = listOf(balance("account-1", 100_000L)),
                transactions =
                    listOf(
                        transaction("transfer", TransactionType.TRANSFER, 40_000L),
                    ),
            )

        val summary = result.currencySummaries.single()

        assertEquals(Money(0L, "TRY"), summary.monthlyIncome)
        assertEquals(Money(0L, "TRY"), summary.monthlyExpense)
        assertEquals(Money(0L, "TRY"), summary.netCashFlow)
        assertEquals(1, result.recentTransactions.size)
    }

    @Test
    fun `includes month start and excludes month end`() {
        val result =
            calculate(
                transactions =
                    listOf(
                        transaction(
                            "before",
                            TransactionType.INCOME,
                            100L,
                            occurredAt = 999L,
                        ),
                        transaction(
                            "start",
                            TransactionType.INCOME,
                            200L,
                            occurredAt = 1_000L,
                        ),
                        transaction(
                            "last",
                            TransactionType.INCOME,
                            300L,
                            occurredAt = 1_999L,
                        ),
                        transaction(
                            "end",
                            TransactionType.INCOME,
                            400L,
                            occurredAt = 2_000L,
                        ),
                    ),
            ).currencySummaries.single()

        assertEquals(Money(500L, "TRY"), result.monthlyIncome)
    }

    @Test
    fun `returns unavailable total when an account balance is unavailable`() {
        val result =
            calculate(
                balances =
                    listOf(
                        balance("account-1", 100_000L),
                        balance("account-2", null),
                        balance("account-3", 50_000L, "USD"),
                    ),
            ).currencySummaries.associateBy { it.currencyCode }

        assertNull(result["TRY"]?.totalBalance)
        assertEquals(Money(50_000L, "USD"), result["USD"]?.totalBalance)
    }

    @Test
    fun `handles aggregate balance overflow`() {
        val result =
            calculate(
                balances =
                    listOf(
                        balance("account-1", Long.MAX_VALUE),
                        balance("account-2", 1L),
                    ),
            ).currencySummaries.single()

        assertNull(result.totalBalance)
    }

    @Test
    fun `handles aggregate balance underflow`() {
        val result =
            calculate(
                balances =
                    listOf(
                        balance("account-1", Long.MIN_VALUE),
                        balance("account-2", -1L),
                    ),
            ).currencySummaries.single()

        assertNull(result.totalBalance)
    }

    @Test
    fun `calculates representable net cash flow despite income overflow`() {
        val result =
            calculate(
                transactions =
                    listOf(
                        transaction("income-1", TransactionType.INCOME, Long.MAX_VALUE),
                        transaction("income-2", TransactionType.INCOME, 10L),
                        transaction("expense", TransactionType.EXPENSE, Long.MAX_VALUE),
                    ),
            ).currencySummaries.single()

        assertNull(result.monthlyIncome)
        assertEquals(Money(Long.MAX_VALUE, "TRY"), result.monthlyExpense)
        assertEquals(Money(10L, "TRY"), result.netCashFlow)
    }

    @Test
    fun `includes archived accounts in total balance`() {
        val result =
            calculate(
                balances =
                    listOf(
                        balance("active", 100_000L),
                        balance("archived", 50_000L, isArchived = true),
                    ),
            ).currencySummaries.single()

        assertEquals(Money(150_000L, "TRY"), result.totalBalance)
    }

    @Test
    fun `preserves negative account balances`() {
        val result =
            calculate(
                balances =
                    listOf(
                        balance("account-1", 10_000L),
                        balance("account-2", -30_000L),
                    ),
            ).currencySummaries.single()

        assertEquals(Money(-20_000L, "TRY"), result.totalBalance)
    }

    @Test
    fun `returns only five most recent transactions`() {
        val transactions =
            (1..8).map { index ->
                transaction(
                    id = "transaction-$index",
                    type = TransactionType.INCOME,
                    amount = 100L,
                    occurredAt = 1_000L + index,
                )
            }

        val result =
            calculate(
                transactions = transactions.reversed(),
            )

        assertEquals(
            listOf(
                "transaction-8",
                "transaction-7",
                "transaction-6",
                "transaction-5",
                "transaction-4",
            ),
            result.recentTransactions.map { it.id },
        )
    }

    @Test
    fun `orders transactions with same occurrence date deterministically`() {
        val first =
            transaction("a", TransactionType.INCOME, 100L)

        val second =
            first.copy(
                id = "b",
                createdAt = first.createdAt + 1L,
            )

        val third =
            first.copy(id = "c")

        val result =
            calculate(
                transactions = listOf(third, first, second),
            )

        assertEquals(
            listOf("b", "a", "c"),
            result.recentTransactions.map { it.id },
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid monthly date range`() {
        useCase(
            accountBalances = emptyList(),
            transactions = emptyList(),
            monthStartInclusive = 2_000L,
            monthEndExclusive = 1_000L,
        )
    }

    private fun calculate(
        balances: List<AccountBalance> = emptyList(),
        transactions: List<Transaction> = emptyList(),
    ): DashboardSummary =
        useCase(
            accountBalances = balances,
            transactions = transactions,
            monthStartInclusive = 1_000L,
            monthEndExclusive = 2_000L,
        )

    private fun balance(
        id: String,
        amount: Long?,
        currency: String = "TRY",
        isArchived: Boolean = false,
    ): AccountBalance =
        AccountBalance(
            account =
                Account(
                    id = id,
                    name = id,
                    type = AccountType.BANK_ACCOUNT,
                    openingBalance = Money(0L, currency),
                    createdAt = 1_000L,
                    updatedAt = 1_000L,
                    isArchived = isArchived,
                ),
            currentBalance =
                amount?.let {
                    Money(it, currency)
                },
        )

    private fun transaction(
        id: String,
        type: TransactionType,
        amount: Long,
        occurredAt: Long = 1_500L,
        currency: String = "TRY",
        accountId: String = "account-1",
    ): Transaction =
        Transaction(
            id = id,
            type = type,
            amount = Money(amount, currency),
            accountId = accountId,
            categoryId =
                if (type == TransactionType.TRANSFER) {
                    null
                } else {
                    "category-1"
                },
            destinationAccountId =
                if (type == TransactionType.TRANSFER) {
                    "destination-account"
                } else {
                    null
                },
            occurredAt = occurredAt,
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )
}
