package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AnalyticsData
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CurrencyAnalytics
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.time.YearMonth

class CalculateAnalyticsUseCase(
    private val calculateCashFlowUseCase: CalculateCashFlowUseCase =
        CalculateCashFlowUseCase(),
    private val calculateCategoryBreakdownUseCase: CalculateCategoryBreakdownUseCase =
        CalculateCategoryBreakdownUseCase(),
    private val calculateMonthlyTrendsUseCase: CalculateMonthlyTrendsUseCase =
        CalculateMonthlyTrendsUseCase(calculateCashFlowUseCase),
    private val calculatePeriodComparisonUseCase: CalculatePeriodComparisonUseCase =
        CalculatePeriodComparisonUseCase(calculateCashFlowUseCase),
) {
    operator fun invoke(
        transactions: List<Transaction>,
        categories: List<Category>,
        period: AnalyticsPeriod,
    ): AnalyticsData {
        val start = period.startInclusive
        val end = period.endExclusive

        val financialTransactions =
            transactions.filter {
                it.type != TransactionType.TRANSFER
            }

        val currentTransactions =
            financialTransactions.filter {
                it.occurredAt >= start &&
                    it.occurredAt < end
            }

        val currencies =
            financialTransactions
                .map { it.amount.currencyCode }
                .distinct()
                .sorted()

        return AnalyticsData(
            period = period,
            currencyAnalytics =
                currencies.map { currencyCode ->
                    calculateCurrencyAnalytics(
                        currencyCode = currencyCode,
                        transactions = financialTransactions,
                        currentTransactions = currentTransactions,
                        categories = categories,
                        period = period,
                    )
                },
        )
    }

    private fun calculateCurrencyAnalytics(
        currencyCode: String,
        transactions: List<Transaction>,
        currentTransactions: List<Transaction>,
        categories: List<Category>,
        period: AnalyticsPeriod,
    ): CurrencyAnalytics =
        CurrencyAnalytics(
            currencyCode = currencyCode,
            summary =
                calculateCashFlowUseCase(
                    currencyCode = currencyCode,
                    transactions = currentTransactions,
                ),
            incomeBreakdown =
                calculateCategoryBreakdownUseCase(
                    transactions = currentTransactions,
                    categories = categories,
                    currencyCode = currencyCode,
                    type = TransactionType.INCOME,
                ),
            expenseBreakdown =
                calculateCategoryBreakdownUseCase(
                    transactions = currentTransactions,
                    categories = categories,
                    currencyCode = currencyCode,
                    type = TransactionType.EXPENSE,
                ),
            monthlyTrends =
                calculateMonthlyTrendsUseCase(
                    transactions = transactions,
                    currencyCode = currencyCode,
                    endMonth = YearMonth.from(period.endDateInclusive),
                    zoneId = period.zoneId,
                ),
            periodComparison =
                calculatePeriodComparisonUseCase(
                    transactions = transactions,
                    currencyCode = currencyCode,
                    period = period,
                ),
        )
}
