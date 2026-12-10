package com.fleaudie.finora.feature.analytics.components

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class AnalyticsDatePickerMapperTest {
    @Test
    fun `local date converts to UTC midnight`() {
        val date = LocalDate.of(2026, 12, 10)

        val millis =
            AnalyticsDatePickerMapper.toPickerMillis(date)

        val expected =
            Instant
                .parse("2026-12-10T00:00:00Z")
                .toEpochMilli()

        assertEquals(expected, millis)
    }

    @Test
    fun `UTC millis converts to correct local date`() {
        val millis =
            Instant
                .parse("2026-12-10T00:00:00Z")
                .toEpochMilli()

        val date =
            AnalyticsDatePickerMapper.fromPickerMillis(
                millis,
            )

        assertEquals(
            LocalDate.of(2026, 12, 10),
            date,
        )
    }

    @Test
    fun `date survives round trip conversion`() {
        val original = LocalDate.of(2026, 12, 31)

        val result =
            AnalyticsDatePickerMapper.fromPickerMillis(
                AnalyticsDatePickerMapper.toPickerMillis(
                    original,
                ),
            )

        assertEquals(original, result)
    }

    @Test
    fun `leap day survives round trip conversion`() {
        val original = LocalDate.of(2028, 2, 29)

        val result =
            AnalyticsDatePickerMapper.fromPickerMillis(
                AnalyticsDatePickerMapper.toPickerMillis(
                    original,
                ),
            )

        assertEquals(original, result)
    }

    @Test
    fun `daylight saving transition date remains unchanged`() {
        val original = LocalDate.of(2026, 3, 29)

        val result =
            AnalyticsDatePickerMapper.fromPickerMillis(
                AnalyticsDatePickerMapper.toPickerMillis(
                    original,
                ),
            )

        assertEquals(original, result)
    }

    @Test
    fun `epoch date converts to zero milliseconds`() {
        val date = LocalDate.of(1970, 1, 1)

        assertEquals(
            0L,
            AnalyticsDatePickerMapper.toPickerMillis(date),
        )
    }
}
