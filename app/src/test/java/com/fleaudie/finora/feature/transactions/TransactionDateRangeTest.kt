package com.fleaudie.finora.feature.transactions

import com.fleaudie.finora.feature.transactions.components.fromPickerDate
import com.fleaudie.finora.feature.transactions.components.toPickerDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class TransactionDateRangeTest {
    private lateinit var originalTimeZone: TimeZone

    @Before
    fun setUp() {
        originalTimeZone = TimeZone.getDefault()

        TimeZone.setDefault(
            TimeZone.getTimeZone("Europe/Istanbul"),
        )
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun `start of day resets time components`() {
        val timestamp = timestamp(2026, 12, 9, 16)

        assertEquals(
            timestamp(2026, 12, 9, 0),
            startOfDay(timestamp),
        )
    }

    @Test
    fun `start of next day advances calendar date`() {
        assertEquals(
            timestamp(2026, 12, 10, 0),
            startOfNextDay(timestamp(2026, 12, 9, 16)),
        )
    }

    @Test
    fun `next day handles month boundary`() {
        assertEquals(
            timestamp(2026, 12, 1, 0),
            startOfNextDay(timestamp(2026, 11, 30, 16)),
        )
    }

    @Test
    fun `next day handles year boundary`() {
        assertEquals(
            timestamp(2027, 1, 1, 0),
            startOfNextDay(timestamp(2026, 12, 31, 16)),
        )
    }

    @Test
    fun `same day range is valid`() {
        val date = timestamp(2026, 12, 9, 12)

        assertTrue(isValidDateRange(date, date))
    }

    @Test
    fun `reversed date range is invalid`() {
        assertFalse(
            isValidDateRange(
                timestamp(2026, 12, 10, 12),
                timestamp(2026, 12, 9, 12),
            ),
        )
    }

    @Test
    fun `open ended date ranges are valid`() {
        val date = timestamp(2026, 12, 9, 12)

        assertTrue(isValidDateRange(null, null))
        assertTrue(isValidDateRange(date, null))
        assertTrue(isValidDateRange(null, date))
    }

    @Test
    fun `picker conversion preserves local calendar date`() {
        val localDate = timestamp(2026, 12, 9, 1)

        val expected =
            timestamp(
                year = 2026,
                month = 12,
                day = 9,
                hour = 0,
                timeZone = TimeZone.getTimeZone("UTC"),
            )

        assertEquals(expected, toPickerDate(localDate))
    }

    @Test
    fun `picker conversion preserves original transaction time`() {
        val original = timestamp(2026, 12, 9, 16)

        val selected =
            timestamp(
                year = 2026,
                month = 12,
                day = 15,
                hour = 0,
                timeZone = TimeZone.getTimeZone("UTC"),
            )

        assertEquals(
            timestamp(2026, 12, 15, 16),
            fromPickerDate(selected, original),
        )
    }

    @Test
    fun `next day handles daylight saving transition`() {
        TimeZone.setDefault(
            TimeZone.getTimeZone("America/New_York"),
        )

        val start = timestamp(2026, 3, 8, 0)
        val next = startOfNextDay(start)

        assertEquals(
            timestamp(2026, 3, 9, 0),
            next,
        )

        assertEquals(
            23L * 60 * 60 * 1000,
            next - start,
        )
    }

    private fun timestamp(
        year: Int,
        month: Int,
        day: Int,
        hour: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long =
        Calendar
            .getInstance(timeZone)
            .apply {
                clear()
                set(year, month - 1, day, hour, 0, 0)
            }.timeInMillis
}
