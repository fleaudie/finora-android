package com.fleaudie.finora.feature.analytics.export

import com.fleaudie.finora.core.model.AnalyticsPeriod

internal object AnalyticsExportFileName {
    fun create(
        period: AnalyticsPeriod,
        currencyCode: String,
    ): String =
        "finora-report-" +
            "${period.startDate}_" +
            "${period.endDateInclusive}_" +
            "$currencyCode.csv"
}
