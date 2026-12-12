package com.fleaudie.finora.ui.util

import com.fleaudie.finora.core.model.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyFormatterTest {
    @Test
    fun `parse converts decimal point to minor units`() {
        val result = MoneyFormatter.parse("125.50", "TRY")

        assertEquals(result, Money(12550L, "TRY"))
    }

    @Test
    fun `parse accepts decimal comma`() {
        val result = MoneyFormatter.parse("125,50", "TRY")

        assertEquals(result, Money(12550L, "TRY"))
    }

    @Test
    fun `parse accepts negative amounts`() {
        val result = MoneyFormatter.parse("-250.75", "TRY")

        assertEquals(result, Money(-25075L, "TRY"))
    }

    @Test
    fun `parse accepts zero`() {
        assertEquals(
            MoneyFormatter.parse("0", "TRY"),
            Money(0L, "TRY"),
        )
    }

    @Test
    fun `parse supports currencies without decimal places`() {
        assertEquals(
            MoneyFormatter.parse("1500", "JPY"),
            Money(1500L, "JPY"),
        )
    }

    @Test
    fun `parse rejects unsupported decimal precision`() {
        assertNull(MoneyFormatter.parse("10.123", "TRY"))
        assertNull(MoneyFormatter.parse("10.5", "JPY"))
    }

    @Test
    fun `parse rejects invalid input`() {
        listOf("", "abc", "--10", "1.2.3", "1e5").forEach { input ->
            assertNull(MoneyFormatter.parse(input, "TRY"))
        }
    }

    @Test
    fun `parse rejects invalid currency`() {
        assertNull(MoneyFormatter.parse("100", "ZZZ"))
    }

    @Test
    fun `parse rejects amounts exceeding long range`() {
        assertNull(
            MoneyFormatter.parse(
                "9223372036854775808",
                "JPY",
            ),
        )
    }

    @Test
    fun `toInput preserves monetary precision`() {
        assertEquals(
            "125.50",
            MoneyFormatter.toInput(Money(12550L, "TRY")),
        )
    }

    @Test
    fun `money survives input conversion round trip`() {
        val money = Money(-123456L, "USD")

        val result =
            MoneyFormatter.parse(
                MoneyFormatter.toInput(money),
                money.currencyCode,
            )

        assertEquals(money, result)
    }

    @Test
    fun `three digit currency preserves precision`() {
        assertEquals(Money(1234L, "KWD"), MoneyFormatter.parse("1.234", "KWD"))
        assertNull(MoneyFormatter.parse("1.2345", "KWD"))
    }

    @Test
    fun `long boundaries survive round trip`() {
        for (currency in listOf("JPY", "TRY", "KWD")) {
            for (amount in listOf(Long.MIN_VALUE, Long.MAX_VALUE)) {
                val money = Money(amount, currency)
                assertEquals(money, MoneyFormatter.parse(MoneyFormatter.toInput(money), currency))
            }
        }
    }
}
