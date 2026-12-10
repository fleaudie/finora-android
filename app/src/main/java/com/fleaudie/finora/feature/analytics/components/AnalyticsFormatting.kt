package com.fleaudie.finora.feature.analytics.components

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.math.BigDecimal
import java.text.NumberFormat

internal fun formatAnalyticsMoney(
    money: Money?,
    unavailable: String,
): String =
    money?.let {
        runCatching {
            MoneyFormatter.format(it)
        }.getOrDefault(unavailable)
    } ?: unavailable

internal fun formatAnalyticsPercentage(
    percentage: BigDecimal?,
    unavailable: String,
): String =
    percentage?.let {
        NumberFormat
            .getPercentInstance()
            .apply {
                minimumFractionDigits = 2
                maximumFractionDigits = 2
            }.format(it.movePointLeft(2))
    } ?: unavailable
