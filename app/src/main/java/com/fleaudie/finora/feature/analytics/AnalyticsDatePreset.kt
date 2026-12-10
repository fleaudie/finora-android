package com.fleaudie.finora.feature.analytics

import com.fleaudie.finora.core.model.AnalyticsPeriod
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private const val LAST_SEVEN_DAYS_OFFSET = 6L
private const val LAST_THIRTY_DAYS_OFFSET = 29L

internal enum class AnalyticsDatePreset {
    THIS_MONTH,
    LAST_MONTH,
    LAST_SEVEN_DAYS,
    LAST_THIRTY_DAYS,
    THIS_YEAR,
    ;

    fun toPeriod(
        today: LocalDate,
        zoneId: ZoneId,
    ): AnalyticsPeriod =
        when (this) {
            THIS_MONTH ->
                AnalyticsPeriod.forMonth(
                    yearMonth = YearMonth.from(today),
                    zoneId = zoneId,
                )

            LAST_MONTH ->
                AnalyticsPeriod.forMonth(
                    yearMonth =
                        YearMonth
                            .from(today)
                            .minusMonths(1),
                    zoneId = zoneId,
                )

            LAST_SEVEN_DAYS ->
                AnalyticsPeriod(
                    startDate =
                        today.minusDays(LAST_SEVEN_DAYS_OFFSET),
                    endDateInclusive = today,
                    zoneId = zoneId,
                )

            LAST_THIRTY_DAYS ->
                AnalyticsPeriod(
                    startDate =
                        today.minusDays(LAST_THIRTY_DAYS_OFFSET),
                    endDateInclusive = today,
                    zoneId = zoneId,
                )

            THIS_YEAR ->
                AnalyticsPeriod(
                    startDate = today.withDayOfYear(1),
                    endDateInclusive = today,
                    zoneId = zoneId,
                )
        }
}
