package com.fleaudie.finora.core.model

data class CurrencyFinancialSummary(
    val currencyCode: String,
    val totalBalance: Money?,
    val monthlyIncome: Money?,
    val monthlyExpense: Money?,
    val netCashFlow: Money?,
)
