package com.fleaudie.finora.core.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

class DashboardPeriodTest {
    @Test
    fun `calculates month boundaries in UTC`() {
        val period =
            DashboardPeriod(
                yearMonth = YearMonth.of(2026, 12),
                zoneId = ZoneId.of("UTC"),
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
    fun `calculates month boundaries in local time zone`() {
        val period =
            DashboardPeriod(
                yearMonth = YearMonth.of(2026, 12),
                zoneId = ZoneId.of("Europe/Istanbul"),
            )

        assertEquals(
            Instant.parse("2026-11-30T21:00:00Z").toEpochMilli(),
            period.startInclusive,
        )

        assertEquals(
            Instant.parse("2026-12-31T21:00:00Z").toEpochMilli(),
            period.endExclusive,
        )
    }

    @Test
    fun `handles leap year February`() {
        val period =
            DashboardPeriod(
                yearMonth = YearMonth.of(2028, 2),
                zoneId = ZoneId.of("UTC"),
            )

        assertEquals(
            Instant.parse("2028-02-01T00:00:00Z").toEpochMilli(),
            period.startInclusive,
        )

        assertEquals(
            Instant.parse("2028-03-01T00:00:00Z").toEpochMilli(),
            period.endExclusive,
        )
    }

    @Test
    fun `handles daylight saving time transition`() {
        val period =
            DashboardPeriod(
                yearMonth = YearMonth.of(2026, 3),
                zoneId = ZoneId.of("Europe/Berlin"),
            )

        assertEquals(
            Instant.parse("2026-02-28T23:00:00Z").toEpochMilli(),
            period.startInclusive,
        )

        assertEquals(
            Instant.parse("2026-03-31T22:00:00Z").toEpochMilli(),
            period.endExclusive,
        )
    }
}
