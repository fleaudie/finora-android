package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.FinancialMetricComparison
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.PeriodComparison
import com.fleaudie.finora.core.model.Transaction
import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

class CalculatePeriodComparisonUseCase(
    private val calculateCashFlowUseCase: CalculateCashFlowUseCase =
        CalculateCashFlowUseCase(),
) {
    operator fun invoke(
        transactions: List<Transaction>,
        currencyCode: String,
        period: AnalyticsPeriod,
    ): PeriodComparison {
        val previousPeriod = period.previousPeriod()

        val currentSummary =
            calculateCashFlowUseCase(
                currencyCode = currencyCode,
                transactions = transactions.forPeriod(period),
            )

        val previousSummary =
            calculateCashFlowUseCase(
                currencyCode = currencyCode,
                transactions = transactions.forPeriod(previousPeriod),
            )

        val currentSavingsRate = currentSummary.savingsRate
        val previousSavingsRate = previousSummary.savingsRate

        return PeriodComparison(
            currentPeriod = period,
            previousPeriod = previousPeriod,
            income =
                compareAmounts(
                    current = currentSummary.totalIncome,
                    previous = previousSummary.totalIncome,
                ),
            expense =
                compareAmounts(
                    current = currentSummary.totalExpense,
                    previous = previousSummary.totalExpense,
                ),
            netCashFlow =
                compareAmounts(
                    current = currentSummary.netCashFlow,
                    previous = previousSummary.netCashFlow,
                ),
            savingsRateChange =
                if (
                    currentSavingsRate != null &&
                    previousSavingsRate != null
                ) {
                    currentSavingsRate.subtract(previousSavingsRate)
                } else {
                    null
                },
        )
    }

    private fun compareAmounts(
        current: Money?,
        previous: Money?,
    ): FinancialMetricComparison {
        if (current == null || previous == null) {
            return FinancialMetricComparison(
                currentAmount = current,
                previousAmount = previous,
                absoluteChange = null,
                percentageChange = null,
            )
        }

        require(current.currencyCode == previous.currencyCode) {
            "Comparison currencies must match."
        }

        val currentAmount =
            BigInteger.valueOf(current.amountInMinorUnits)

        val previousAmount =
            BigInteger.valueOf(previous.amountInMinorUnits)

        val difference = currentAmount.subtract(previousAmount)

        return FinancialMetricComparison(
            currentAmount = current,
            previousAmount = previous,
            absoluteChange =
                difference.toMoneyOrNull(current.currencyCode),
            percentageChange =
                calculatePercentageChange(
                    difference = difference,
                    previous = previousAmount,
                ),
        )
    }

    private fun calculatePercentageChange(
        difference: BigInteger,
        previous: BigInteger,
    ): BigDecimal? {
        if (previous == BigInteger.ZERO) {
            return null
        }

        return BigDecimal(difference)
            .multiply(BigDecimal.valueOf(PERCENTAGE_MULTIPLIER))
            .divide(
                BigDecimal(previous.abs()),
                PERCENTAGE_SCALE,
                RoundingMode.HALF_UP,
            )
    }

    private fun List<Transaction>.forPeriod(period: AnalyticsPeriod): List<Transaction> {
        val start = period.startInclusive
        val end = period.endExclusive

        return filter {
            it.occurredAt >= start &&
                it.occurredAt < end
        }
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
