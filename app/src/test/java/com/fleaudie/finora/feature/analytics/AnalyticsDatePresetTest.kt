package com.fleaudie.finora.feature.analytics

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class AnalyticsDatePresetTest {
    private val today = LocalDate.of(2026, 12, 10)
    private val zoneId = ZoneId.of("Europe/Istanbul")

    @Test
    fun `this month returns full calendar month`() {
        val period =
            AnalyticsDatePreset.THIS_MONTH.toPeriod(
                today,
                zoneId,
            )

        assertEquals(
            LocalDate.of(2026, 12, 1),
            period.startDate,
        )
        assertEquals(
            LocalDate.of(2026, 12, 31),
            period.endDateInclusive,
        )
    }

    @Test
    fun `last month returns previous calendar month`() {
        val period =
            AnalyticsDatePreset.LAST_MONTH.toPeriod(
                today,
                zoneId,
            )

        assertEquals(
            LocalDate.of(2026, 11, 1),
            period.startDate,
        )
        assertEquals(
            LocalDate.of(2026, 11, 30),
            period.endDateInclusive,
        )
    }

    @Test
    fun `last seven days includes today`() {
        val period =
            AnalyticsDatePreset.LAST_SEVEN_DAYS.toPeriod(
                today,
                zoneId,
            )

        assertEquals(
            LocalDate.of(2026, 12, 4),
            period.startDate,
        )
        assertEquals(today, period.endDateInclusive)
        assertEquals(7L, period.dayCount)
    }

    @Test
    fun `last thirty days includes today`() {
        val period =
            AnalyticsDatePreset.LAST_THIRTY_DAYS.toPeriod(
                today,
                zoneId,
            )

        assertEquals(
            LocalDate.of(2026, 11, 11),
            period.startDate,
        )
        assertEquals(today, period.endDateInclusive)
        assertEquals(30L, period.dayCount)
    }

    @Test
    fun `this year returns year to date`() {
        val period =
            AnalyticsDatePreset.THIS_YEAR.toPeriod(
                today,
                zoneId,
            )

        assertEquals(
            LocalDate.of(2026, 1, 1),
            period.startDate,
        )
        assertEquals(today, period.endDateInclusive)
    }

    @Test
    fun `last month handles year boundary`() {
        val period =
            AnalyticsDatePreset.LAST_MONTH.toPeriod(
                LocalDate.of(2026, 1, 10),
                zoneId,
            )

        assertEquals(
            LocalDate.of(2025, 12, 1),
            period.startDate,
        )
        assertEquals(
            LocalDate.of(2025, 12, 31),
            period.endDateInclusive,
        )
    }

    @Test
    fun `last month handles leap year`() {
        val period =
            AnalyticsDatePreset.LAST_MONTH.toPeriod(
                LocalDate.of(2028, 3, 10),
                zoneId,
            )

        assertEquals(
            LocalDate.of(2028, 2, 1),
            period.startDate,
        )
        assertEquals(
            LocalDate.of(2028, 2, 29),
            period.endDateInclusive,
        )
        assertEquals(29L, period.dayCount)
    }

    @Test
    fun `presets preserve requested time zone`() {
        AnalyticsDatePreset.entries.forEach { preset ->
            val period =
                preset.toPeriod(
                    today,
                    zoneId,
                )

            assertEquals(zoneId, period.zoneId)
        }
    }

    @Test
    fun `last seven days handles year boundary`() {
        val period =
            AnalyticsDatePreset.LAST_SEVEN_DAYS.toPeriod(
                LocalDate.of(2026, 1, 3),
                zoneId,
            )

        assertEquals(
            LocalDate.of(2025, 12, 28),
            period.startDate,
        )
        assertEquals(
            LocalDate.of(2026, 1, 3),
            period.endDateInclusive,
        )
        assertEquals(7L, period.dayCount)
    }
}
