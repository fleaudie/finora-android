package com.fleaudie.finora.feature.analytics

import java.time.LocalDate
import java.time.YearMonth

sealed interface AnalyticsAction {
    data object Retry : AnalyticsAction

    data class SelectCurrency(
        val currencyCode: String,
    ) : AnalyticsAction

    data class SelectMonth(
        val month: YearMonth,
    ) : AnalyticsAction

    data class SelectDateRange(
        val startDate: LocalDate,
        val endDateInclusive: LocalDate,
    ) : AnalyticsAction

    data object PreviousMonth : AnalyticsAction

    data object NextMonth : AnalyticsAction

    data object ResetPeriod : AnalyticsAction
}
