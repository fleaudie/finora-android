package com.fleaudie.finora.core.model

import java.math.BigDecimal

data class FinancialMetricComparison(
    val currentAmount: Money?,
    val previousAmount: Money?,
    val absoluteChange: Money?,
    val percentageChange: BigDecimal?,
)
