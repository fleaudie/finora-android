package com.fleaudie.finora.core.model

data class CurrencyAnalytics(
    val currencyCode: String,
    val summary: CashFlowSummary,
    val incomeBreakdown: List<CategoryBreakdownItem>,
    val expenseBreakdown: List<CategoryBreakdownItem>,
    val monthlyTrends: List<MonthlyTrendItem>,
    val periodComparison: PeriodComparison,
)
