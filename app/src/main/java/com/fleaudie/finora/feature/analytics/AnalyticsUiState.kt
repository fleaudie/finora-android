package com.fleaudie.finora.feature.analytics

import com.fleaudie.finora.core.model.AnalyticsData
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.CurrencyAnalytics

sealed interface AnalyticsUiState {
    val period: AnalyticsPeriod

    data class Loading(
        override val period: AnalyticsPeriod,
    ) : AnalyticsUiState

    data class Empty(
        override val period: AnalyticsPeriod,
    ) : AnalyticsUiState

    data class Content(
        val data: AnalyticsData,
        val selectedCurrencyCode: String,
    ) : AnalyticsUiState {
        override val period: AnalyticsPeriod
            get() = data.period

        val availableCurrencies: List<String>
            get() = data.currencyAnalytics.map { it.currencyCode }

        val selectedAnalytics: CurrencyAnalytics
            get() =
                data.currencyAnalytics.first {
                    it.currencyCode == selectedCurrencyCode
                }
    }

    data class Error(
        override val period: AnalyticsPeriod,
    ) : AnalyticsUiState
}
