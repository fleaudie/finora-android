package com.fleaudie.finora.feature.analytics.export

import com.fleaudie.finora.core.model.AnalyticsPeriod
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class AnalyticsExportFileNameTest {
    private val zoneId = ZoneId.of("UTC")

    @Test
    fun `monthly report uses correct filename`() {
        val period =
            AnalyticsPeriod.forMonth(
                yearMonth = YearMonth.of(2026, 12),
                zoneId = zoneId,
            )

        val result =
            AnalyticsExportFileName.create(
                period = period,
                currencyCode = "TRY",
            )

        assertEquals(
            "finora-report-2026-12-01_2026-12-31_TRY.csv",
            result,
        )
    }

    @Test
    fun `custom date range uses correct filename`() {
        val period =
            AnalyticsPeriod(
                startDate = LocalDate.of(2026, 11, 11),
                endDateInclusive =
                    LocalDate.of(2026, 12, 10),
                zoneId = zoneId,
            )

        val result =
            AnalyticsExportFileName.create(
                period = period,
                currencyCode = "USD",
            )

        assertEquals(
            "finora-report-2026-11-11_2026-12-10_USD.csv",
            result,
        )
    }

    @Test
    fun `single day report uses correct filename`() {
        val date = LocalDate.of(2026, 12, 10)

        val period =
            AnalyticsPeriod(
                startDate = date,
                endDateInclusive = date,
                zoneId = zoneId,
            )

        val result =
            AnalyticsExportFileName.create(
                period = period,
                currencyCode = "EUR",
            )

        assertEquals(
            "finora-report-2026-12-10_2026-12-10_EUR.csv",
            result,
        )
    }
}
