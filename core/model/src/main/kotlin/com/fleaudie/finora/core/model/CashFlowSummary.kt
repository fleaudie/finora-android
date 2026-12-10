package com.fleaudie.finora.core.model

import java.math.BigDecimal

data class CashFlowSummary(
    val currencyCode: String,
    val totalIncome: Money?,
    val totalExpense: Money?,
    val netCashFlow: Money?,
    val savingsRate: BigDecimal?,
)
