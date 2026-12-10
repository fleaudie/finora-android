package com.fleaudie.finora.core.model

import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class AnalyticsPeriod(
    val startDate: LocalDate,
    val endDateInclusive: LocalDate,
    val zoneId: ZoneId,
) {
    init {
        require(!endDateInclusive.isBefore(startDate)) {
            "Analytics end date must not be before start date."
        }
    }

    val startInclusive: Long
        get() =
            startDate
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()

    val endExclusive: Long
        get() =
            endDateInclusive
                .plusDays(1)
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()

    val dayCount: Long
        get() =
            ChronoUnit.DAYS.between(
                startDate,
                endDateInclusive,
            ) + 1L

    fun previousPeriod(): AnalyticsPeriod {
        val month = YearMonth.from(startDate)

        if (
            startDate == month.atDay(1) &&
            endDateInclusive == month.atEndOfMonth()
        ) {
            return forMonth(
                yearMonth = month.minusMonths(1),
                zoneId = zoneId,
            )
        }

        return AnalyticsPeriod(
            startDate = startDate.minusDays(dayCount),
            endDateInclusive = startDate.minusDays(1),
            zoneId = zoneId,
        )
    }

    companion object {
        fun forMonth(
            yearMonth: YearMonth,
            zoneId: ZoneId,
        ): AnalyticsPeriod =
            AnalyticsPeriod(
                startDate = yearMonth.atDay(1),
                endDateInclusive = yearMonth.atEndOfMonth(),
                zoneId = zoneId,
            )
    }
}
