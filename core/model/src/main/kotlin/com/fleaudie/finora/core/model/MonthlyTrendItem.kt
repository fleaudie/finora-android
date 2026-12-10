package com.fleaudie.finora.core.model

import java.time.YearMonth

data class MonthlyTrendItem(
    val month: YearMonth,
    val summary: CashFlowSummary,
)
