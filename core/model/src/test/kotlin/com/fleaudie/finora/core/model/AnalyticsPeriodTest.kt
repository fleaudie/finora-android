package com.fleaudie.finora.core.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class AnalyticsPeriodTest {
    private val zoneId = ZoneId.of("UTC")

    @Test
    fun `creates monthly period`() {
        val period =
            AnalyticsPeriod.forMonth(
                yearMonth = YearMonth.of(2026, 12),
                zoneId = zoneId,
            )

        assertEquals(
            LocalDate.of(2026, 12, 1),
            period.startDate,
        )

        assertEquals(
            LocalDate.of(2026, 12, 31),
            period.endDateInclusive,
        )

        assertEquals(31L, period.dayCount)
    }

    @Test
    fun `calculates inclusive start and exclusive end`() {
        val period =
            AnalyticsPeriod.forMonth(
                yearMonth = YearMonth.of(2026, 12),
                zoneId = zoneId,
            )

        assertEquals(
            Instant.parse("2026-12-01T00:00:00Z").toEpochMilli(),
            period.startInclusive,
        )

        assertEquals(
            Instant.parse("2027-01-01T00:00:00Z").toEpochMilli(),
            period.endExclusive,
        )
    }

    @Test
    fun `returns previous calendar month`() {
        val period =
            AnalyticsPeriod.forMonth(
                yearMonth = YearMonth.of(2026, 12),
                zoneId = zoneId,
            )

        val previous = period.previousPeriod()

        assertEquals(
            LocalDate.of(2026, 11, 1),
            previous.startDate,
        )

        assertEquals(
            LocalDate.of(2026, 11, 30),
            previous.endDateInclusive,
        )
    }

    @Test
    fun `returns previous custom period with equal day count`() {
        val period =
            AnalyticsPeriod(
                startDate = LocalDate.of(2026, 12, 10),
                endDateInclusive = LocalDate.of(2026, 12, 20),
                zoneId = zoneId,
            )

        val previous = period.previousPeriod()

        assertEquals(
            LocalDate.of(2026, 11, 29),
            previous.startDate,
        )

        assertEquals(
            LocalDate.of(2026, 12, 9),
            previous.endDateInclusive,
        )

        assertEquals(period.dayCount, previous.dayCount)
    }

    @Test
    fun `supports single day period`() {
        val date = LocalDate.of(2026, 12, 10)

        val period =
            AnalyticsPeriod(
                startDate = date,
                endDateInclusive = date,
                zoneId = zoneId,
            )

        assertEquals(1L, period.dayCount)
        assertEquals(date.minusDays(1), period.previousPeriod().startDate)
    }

    @Test
    fun `supports leap year February`() {
        val period =
            AnalyticsPeriod.forMonth(
                yearMonth = YearMonth.of(2028, 2),
                zoneId = zoneId,
            )

        assertEquals(29L, period.dayCount)
    }

    @Test
    fun `respects daylight saving time boundaries`() {
        val date = LocalDate.of(2026, 3, 29)

        val period =
            AnalyticsPeriod(
                startDate = date,
                endDateInclusive = date,
                zoneId = ZoneId.of("Europe/Berlin"),
            )

        assertEquals(1L, period.dayCount)

        assertEquals(
            23L * 60L * 60L * 1000L,
            period.endExclusive - period.startInclusive,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid date range`() {
        AnalyticsPeriod(
            startDate = LocalDate.of(2026, 12, 20),
            endDateInclusive = LocalDate.of(2026, 12, 10),
            zoneId = zoneId,
        )
    }
}
