package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AccountBalance
import com.fleaudie.finora.core.model.CurrencyFinancialSummary
import com.fleaudie.finora.core.model.DashboardSummary
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.math.BigInteger

class CalculateDashboardSummaryUseCase {
    operator fun invoke(
        accountBalances: List<AccountBalance>,
        transactions: List<Transaction>,
        monthStartInclusive: Long,
        monthEndExclusive: Long,
    ): DashboardSummary {
        require(monthStartInclusive < monthEndExclusive) {
            "Invalid dashboard date range."
        }

        val monthlyTransactions =
            transactions.filter { transaction ->
                transaction.occurredAt >= monthStartInclusive &&
                    transaction.occurredAt < monthEndExclusive &&
                    transaction.type != TransactionType.TRANSFER
            }

        val balancesByCurrency =
            accountBalances.groupBy {
                it.account.openingBalance.currencyCode
            }

        val transactionsByCurrency =
            monthlyTransactions.groupBy {
                it.amount.currencyCode
            }

        val currencies =
            (
                balancesByCurrency.keys +
                    transactionsByCurrency.keys
            ).sorted()

        val currencySummaries =
            currencies.map { currencyCode ->
                calculateCurrencySummary(
                    currencyCode = currencyCode,
                    accountBalances =
                        balancesByCurrency[currencyCode].orEmpty(),
                    transactions =
                        transactionsByCurrency[currencyCode].orEmpty(),
                )
            }

        val recentTransactions =
            transactions
                .sortedWith(
                    compareByDescending<Transaction> {
                        it.occurredAt
                    }.thenByDescending {
                        it.createdAt
                    }.thenBy {
                        it.id
                    },
                ).take(RECENT_TRANSACTION_LIMIT)

        return DashboardSummary(
            currencySummaries = currencySummaries,
            accountBalances = accountBalances,
            recentTransactions = recentTransactions,
        )
    }

    private fun calculateCurrencySummary(
        currencyCode: String,
        accountBalances: List<AccountBalance>,
        transactions: List<Transaction>,
    ): CurrencyFinancialSummary {
        val income =
            sumTransactions(
                transactions = transactions,
                type = TransactionType.INCOME,
            )

        val expense =
            sumTransactions(
                transactions = transactions,
                type = TransactionType.EXPENSE,
            )

        return CurrencyFinancialSummary(
            currencyCode = currencyCode,
            totalBalance =
                calculateTotalBalance(
                    accountBalances = accountBalances,
                    currencyCode = currencyCode,
                ),
            monthlyIncome = income.toMoneyOrNull(currencyCode),
            monthlyExpense = expense.toMoneyOrNull(currencyCode),
            netCashFlow =
                income
                    .subtract(expense)
                    .toMoneyOrNull(currencyCode),
        )
    }

    private fun calculateTotalBalance(
        accountBalances: List<AccountBalance>,
        currencyCode: String,
    ): Money? {
        var total = BigInteger.ZERO

        accountBalances.forEach { accountBalance ->
            val balance = accountBalance.currentBalance

            if (balance == null || balance.currencyCode != currencyCode) {
                return null
            }

            total =
                total.add(
                    BigInteger.valueOf(
                        balance.amountInMinorUnits,
                    ),
                )
        }

        return total.toMoneyOrNull(currencyCode)
    }

    private fun sumTransactions(
        transactions: List<Transaction>,
        type: TransactionType,
    ): BigInteger =
        transactions
            .filter { it.type == type }
            .fold(BigInteger.ZERO) { total, transaction ->
                total.add(
                    BigInteger.valueOf(
                        transaction.amount.amountInMinorUnits,
                    ),
                )
            }

    private fun BigInteger.toMoneyOrNull(currencyCode: String): Money? =
        try {
            Money(
                amountInMinorUnits = longValueExact(),
                currencyCode = currencyCode,
            )
        } catch (_: ArithmeticException) {
            null
        }

    private companion object {
        const val RECENT_TRANSACTION_LIMIT = 5
    }
}
