package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.core.model.BudgetStatus
import com.fleaudie.finora.core.model.DashboardPeriod
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.math.BigInteger
import java.time.ZoneId

class CalculateBudgetProgressUseCase {
    operator fun invoke(
        budget: Budget,
        transactions: List<Transaction>,
        zoneId: ZoneId,
    ): BudgetProgress {
        require(budget.amount.amountInMinorUnits > 0) {
            "Budget amount must be positive."
        }

        val period =
            DashboardPeriod(
                yearMonth = budget.month,
                zoneId = zoneId,
            )

        val budgetAmount =
            BigInteger.valueOf(budget.amount.amountInMinorUnits)

        val spentAmount =
            calculateSpentAmount(
                budget = budget,
                transactions = transactions,
                period = period,
            )

        val remainingAmount =
            budgetAmount.subtract(spentAmount)

        val usagePercentage =
            spentAmount.toDouble() /
                budgetAmount.toDouble() * PERCENTAGE_MULTIPLIER

        return BudgetProgress(
            budget = budget,
            spentAmount =
                toMoneyOrNull(spentAmount, budget.amount.currencyCode),
            remainingAmount =
                toMoneyOrNull(remainingAmount, budget.amount.currencyCode),
            usagePercentage = usagePercentage,
            status =
                calculateStatus(
                    spentAmount = spentAmount,
                    budgetAmount = budgetAmount,
                ),
        )
    }

    private fun toMoneyOrNull(
        amount: BigInteger,
        currencyCode: String,
    ): Money? =
        try {
            Money(amount.longValueExact(), currencyCode)
        } catch (_: ArithmeticException) {
            null
        }

    private fun calculateSpentAmount(
        budget: Budget,
        transactions: List<Transaction>,
        period: DashboardPeriod,
    ): BigInteger {
        val startInclusive = period.startInclusive
        val endExclusive = period.endExclusive

        return transactions
            .asSequence()
            .filter { transaction ->
                transaction.type == TransactionType.EXPENSE &&
                    transaction.categoryId == budget.categoryId &&
                    transaction.amount.currencyCode == budget.amount.currencyCode &&
                    transaction.occurredAt >= startInclusive &&
                    transaction.occurredAt < endExclusive
            }.fold(BigInteger.ZERO) { total, transaction ->
                total.add(
                    BigInteger.valueOf(
                        transaction.amount.amountInMinorUnits,
                    ),
                )
            }
    }

    private fun calculateStatus(
        spentAmount: BigInteger,
        budgetAmount: BigInteger,
    ): BudgetStatus =
        when {
            spentAmount > budgetAmount ->
                BudgetStatus.EXCEEDED

            spentAmount == budgetAmount ->
                BudgetStatus.LIMIT_REACHED

            spentAmount.multiply(BigInteger.valueOf(PERCENTAGE_MULTIPLIER)) >=
                budgetAmount.multiply(BigInteger.valueOf(WARNING_THRESHOLD)) ->
                BudgetStatus.WARNING

            else ->
                BudgetStatus.NORMAL
        }

    private companion object {
        const val PERCENTAGE_MULTIPLIER = 100L
        const val WARNING_THRESHOLD = 80L
    }
}
