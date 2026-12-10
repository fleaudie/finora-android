package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.CategoryBreakdownItem
import com.fleaudie.finora.core.model.CurrencyAnalytics
import com.fleaudie.finora.core.model.FinancialMetricComparison
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.PeriodComparison
import java.math.BigDecimal

class GenerateAnalyticsCsvUseCase {
    operator fun invoke(
        period: AnalyticsPeriod,
        analytics: CurrencyAnalytics,
    ): String =
        buildString {
            appendRow(
                "Section",
                "Item",
                "Period Start",
                "Period End",
                "Currency",
                "Amount",
                "Previous Amount",
                "Change",
                "Percentage",
                "Transaction Count",
            )

            appendSummary(period, analytics)
            appendBreakdowns(period, analytics)
            appendMonthlyTrends(analytics)
            appendComparison(
                analytics.periodComparison,
                analytics.currencyCode,
            )
        }

    private fun StringBuilder.appendSummary(
        period: AnalyticsPeriod,
        analytics: CurrencyAnalytics,
    ) {
        val summary = analytics.summary

        appendMetric(
            section = "Summary",
            item = "Income",
            period = period,
            currencyCode = analytics.currencyCode,
            amount = summary.totalIncome,
        )

        appendMetric(
            section = "Summary",
            item = "Expenses",
            period = period,
            currencyCode = analytics.currencyCode,
            amount = summary.totalExpense,
        )

        appendMetric(
            section = "Summary",
            item = "Net Cash Flow",
            period = period,
            currencyCode = analytics.currencyCode,
            amount = summary.netCashFlow,
        )

        appendMetric(
            section = "Summary",
            item = "Savings Rate",
            period = period,
            currencyCode = analytics.currencyCode,
            percentage = summary.savingsRate,
        )
    }

    private fun StringBuilder.appendBreakdowns(
        period: AnalyticsPeriod,
        analytics: CurrencyAnalytics,
    ) {
        appendCategoryBreakdown(
            section = "Income Breakdown",
            items = analytics.incomeBreakdown,
            period = period,
            currencyCode = analytics.currencyCode,
        )

        appendCategoryBreakdown(
            section = "Expense Breakdown",
            items = analytics.expenseBreakdown,
            period = period,
            currencyCode = analytics.currencyCode,
        )
    }

    private fun StringBuilder.appendCategoryBreakdown(
        section: String,
        items: List<CategoryBreakdownItem>,
        period: AnalyticsPeriod,
        currencyCode: String,
    ) {
        items.forEach { item ->
            appendRow(
                section,
                AnalyticsCsvFormatter.sanitizeText(
                    item.category?.name
                        ?: "Unknown Category (${item.categoryId})",
                ),
                period.startDate.toString(),
                period.endDateInclusive.toString(),
                currencyCode,
                AnalyticsCsvFormatter.formatMoney(
                    item.totalAmount,
                ),
                "",
                "",
                AnalyticsCsvFormatter.formatDecimal(
                    item.percentage,
                ),
                item.transactionCount.toString(),
            )
        }
    }

    private fun StringBuilder.appendMonthlyTrends(analytics: CurrencyAnalytics) {
        analytics.monthlyTrends.forEach { trend ->
            val period =
                AnalyticsPeriod.forMonth(
                    yearMonth = trend.month,
                    zoneId =
                        analytics.periodComparison
                            .currentPeriod.zoneId,
                )

            val summary = trend.summary

            appendMetric(
                section = "Monthly Trends",
                item = "Income",
                period = period,
                currencyCode = analytics.currencyCode,
                amount = summary.totalIncome,
            )

            appendMetric(
                section = "Monthly Trends",
                item = "Expenses",
                period = period,
                currencyCode = analytics.currencyCode,
                amount = summary.totalExpense,
            )

            appendMetric(
                section = "Monthly Trends",
                item = "Net Cash Flow",
                period = period,
                currencyCode = analytics.currencyCode,
                amount = summary.netCashFlow,
            )

            appendMetric(
                section = "Monthly Trends",
                item = "Savings Rate",
                period = period,
                currencyCode = analytics.currencyCode,
                percentage = summary.savingsRate,
            )
        }
    }

    private fun StringBuilder.appendComparison(
        comparison: PeriodComparison,
        currencyCode: String,
    ) {
        appendComparisonMetric(
            item = "Income",
            metric = comparison.income,
            period = comparison.currentPeriod,
            currencyCode = currencyCode,
        )

        appendComparisonMetric(
            item = "Expenses",
            metric = comparison.expense,
            period = comparison.currentPeriod,
            currencyCode = currencyCode,
        )

        appendComparisonMetric(
            item = "Net Cash Flow",
            metric = comparison.netCashFlow,
            period = comparison.currentPeriod,
            currencyCode = currencyCode,
        )

        appendMetric(
            section = "Period Comparison",
            item = "Savings Rate Change (pp)",
            period = comparison.currentPeriod,
            currencyCode = currencyCode,
            percentage = comparison.savingsRateChange,
        )

        appendMetric(
            section = "Comparison Metadata",
            item = "Previous Period",
            period = comparison.previousPeriod,
            currencyCode = currencyCode,
        )
    }

    private fun StringBuilder.appendComparisonMetric(
        item: String,
        metric: FinancialMetricComparison,
        period: AnalyticsPeriod,
        currencyCode: String,
    ) {
        appendRow(
            "Period Comparison",
            item,
            period.startDate.toString(),
            period.endDateInclusive.toString(),
            currencyCode,
            AnalyticsCsvFormatter.formatMoney(
                metric.currentAmount,
            ),
            AnalyticsCsvFormatter.formatMoney(
                metric.previousAmount,
            ),
            AnalyticsCsvFormatter.formatMoney(
                metric.absoluteChange,
            ),
            AnalyticsCsvFormatter.formatDecimal(
                metric.percentageChange,
            ),
            "",
        )
    }

    private fun StringBuilder.appendMetric(
        section: String,
        item: String,
        period: AnalyticsPeriod,
        currencyCode: String,
        amount: Money? = null,
        percentage: BigDecimal? = null,
    ) {
        appendRow(
            section,
            item,
            period.startDate.toString(),
            period.endDateInclusive.toString(),
            currencyCode,
            AnalyticsCsvFormatter.formatMoney(amount),
            "",
            "",
            AnalyticsCsvFormatter.formatDecimal(percentage),
            "",
        )
    }

    private fun StringBuilder.appendRow(vararg values: String) {
        append(
            values.joinToString(",") { value ->
                AnalyticsCsvFormatter.escapeCsv(value)
            },
        )

        append("\r\n")
    }
}
