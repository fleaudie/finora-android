package com.fleaudie.finora.core.model

data class AnalyticsData(
    val period: AnalyticsPeriod,
    val currencyAnalytics: List<CurrencyAnalytics>,
)
