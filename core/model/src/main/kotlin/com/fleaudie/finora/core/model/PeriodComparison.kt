package com.fleaudie.finora.core.model

import java.math.BigDecimal

data class PeriodComparison(
    val currentPeriod: AnalyticsPeriod,
    val previousPeriod: AnalyticsPeriod,
    val income: FinancialMetricComparison,
    val expense: FinancialMetricComparison,
    val netCashFlow: FinancialMetricComparison,
    val savingsRateChange: BigDecimal?,
)
