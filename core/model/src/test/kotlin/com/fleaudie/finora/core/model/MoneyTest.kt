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

    @Test(expected = IllegalArgumentException::class)
    fun `rejects lowercase currency code`() {
        Money(1000L, "try")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid currency code length`() {
        Money(1000L, "TR")
    }
}
