package com.fleaudie.finora.core.model

import java.time.YearMonth
import java.time.ZoneId

data class DashboardPeriod(
    val yearMonth: YearMonth,
    val zoneId: ZoneId,
) {
    val startInclusive: Long
        get() =
            yearMonth
                .atDay(1)
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()

    val endExclusive: Long
        get() =
            yearMonth
                .plusMonths(1)
                .atDay(1)
                .atStartOfDay(zoneId)
                .toInstant()
                .toEpochMilli()
}
