package com.fleaudie.finora.core.model

data class DashboardSummary(
    val currencySummaries: List<CurrencyFinancialSummary>,
    val accountBalances: List<AccountBalance>,
    val recentTransactions: List<Transaction>,
)
