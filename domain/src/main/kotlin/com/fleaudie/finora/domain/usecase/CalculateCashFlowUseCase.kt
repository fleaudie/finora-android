package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.CashFlowSummary
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

class CalculateCashFlowUseCase {
    operator fun invoke(
        currencyCode: String,
        transactions: List<Transaction>,
    ): CashFlowSummary {
        require(currencyCode.matches(Regex("[A-Z]{3}"))) {
            "Invalid currency code."
        }

        val currencyTransactions =
            transactions.filter {
                it.amount.currencyCode == currencyCode
            }

        val income =
            sumTransactions(
                transactions = currencyTransactions,
                type = TransactionType.INCOME,
            )

        val expense =
            sumTransactions(
                transactions = currencyTransactions,
                type = TransactionType.EXPENSE,
            )

        val netCashFlow = income.subtract(expense)

        return CashFlowSummary(
            currencyCode = currencyCode,
            totalIncome = income.toMoneyOrNull(currencyCode),
            totalExpense = expense.toMoneyOrNull(currencyCode),
            netCashFlow = netCashFlow.toMoneyOrNull(currencyCode),
            savingsRate =
                calculateSavingsRate(
                    income = income,
                    netCashFlow = netCashFlow,
                ),
        )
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

    private fun calculateSavingsRate(
        income: BigInteger,
        netCashFlow: BigInteger,
    ): BigDecimal? {
        if (income == BigInteger.ZERO) {
            return null
        }

        return BigDecimal(netCashFlow)
            .multiply(BigDecimal.valueOf(PERCENTAGE_MULTIPLIER))
            .divide(
                BigDecimal(income),
                PERCENTAGE_SCALE,
                RoundingMode.HALF_UP,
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
        const val PERCENTAGE_MULTIPLIER = 100L
        const val PERCENTAGE_SCALE = 2
    }
}
