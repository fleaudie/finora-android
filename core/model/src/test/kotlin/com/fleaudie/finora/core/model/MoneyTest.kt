package com.fleaudie.finora.core.model

import junit.framework.TestCase.assertEquals
import org.junit.Test

class MoneyTest {
    @Test
    fun `creates money with valid values`() {
        val money = Money(14999L, "TRY")

        assertEquals(14999L, money.amountInMinorUnits)
        assertEquals("TRY", money.currencyCode)
    }

    @Test
    fun `accepts supported currency codes`() {
        val currencyCodes =
            listOf(
                "TRY",
                "USD",
                "EUR",
                "GBP",
                "CHF",
                "CAD",
                "AUD",
                "JPY",
                "KWD",
                "BHD",
            )

        currencyCodes.forEach { currencyCode ->
            val money = Money(1000L, currencyCode)

            assertEquals(currencyCode, money.currencyCode)
            assertEquals(1000L, money.amountInMinorUnits)
        }
    }

    @Test
    fun `accepts currency with zero fraction digits`() {
        val money = Money(1000L, "JPY")

        assertEquals(1000L, money.amountInMinorUnits)
        assertEquals("JPY", money.currencyCode)
    }

    @Test
    fun `accepts currency with three fraction digits`() {
        val money = Money(1000L, "KWD")

        assertEquals(1000L, money.amountInMinorUnits)
        assertEquals("KWD", money.currencyCode)
    }

    @Test
    fun `accepts zero amount`() {
        val money = Money(0L, "TRY")

        assertEquals(0L, money.amountInMinorUnits)
    }

    @Test
    fun `accepts negative amount`() {
        val money = Money(-1000L, "TRY")

        assertEquals(-1000L, money.amountInMinorUnits)
    }

    @Test
    fun `accepts maximum long amount`() {
        val money = Money(Long.MAX_VALUE, "TRY")

        assertEquals(Long.MAX_VALUE, money.amountInMinorUnits)
    }

    @Test
    fun `accepts minimum long amount`() {
        val money = Money(Long.MIN_VALUE, "TRY")

        assertEquals(Long.MIN_VALUE, money.amountInMinorUnits)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects lowercase currency code`() {
        Money(1000L, "try")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects mixed case currency code`() {
        Money(1000L, "Try")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid currency code length`() {
        Money(1000L, "TR")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects excessively long currency code`() {
        Money(1000L, "TRYY")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects empty currency code`() {
        Money(1000L, "")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects blank currency code`() {
        Money(1000L, "   ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects currency code containing digits`() {
        Money(1000L, "US1")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects currency code containing whitespace`() {
        Money(1000L, " USD")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects unknown currency code`() {
        Money(1000L, "ZZZ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects no currency code`() {
        Money(1000L, "XXX")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects currency without supported fraction digits`() {
        Money(1000L, "XAU")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `copy rejects invalid currency code`() {
        Money(1000L, "TRY").copy(currencyCode = "ZZZ")
    }

    @Test
    fun `copy preserves valid monetary values`() {
        val original = Money(1000L, "TRY")
        val copied = original.copy(amountInMinorUnits = 2000L)

        assertEquals(1000L, original.amountInMinorUnits)
        assertEquals(2000L, copied.amountInMinorUnits)
        assertEquals("TRY", copied.currencyCode)
    }
}
