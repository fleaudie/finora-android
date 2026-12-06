package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import junit.framework.TestCase.assertEquals
import org.junit.Test

class AddMoneyUseCaseTest {
    private val useCase = AddMoneyUseCase()

    @Test
    fun `adds amounts with the same currency`() {
        val first = Money(1000L, "TRY")
        val second = Money(2500L, "TRY")

        val result = useCase(first, second)

        assertEquals(Money(3500L, "TRY"), result)
    }

    @Test
    fun `adds negative amounts correctly`() {
        val first = Money(5000L, "TRY")
        val second = Money(-2000L, "TRY")

        val result = useCase(first, second)

        assertEquals(Money(3000L, "TRY"), result)
    }

    @Test
    fun `adding zero preserves the amount`() {
        val first = Money(1000L, "TRY")
        val second = Money(0L, "TRY")

        assertEquals(first, useCase(first, second))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects amounts with different currencies`() {
        useCase(
            Money(1000L, "TRY"),
            Money(1000L, "USD"),
        )
    }

    @Test(expected = ArithmeticException::class)
    fun `rejects arithmetic overflow`() {
        useCase(
            Money(Long.MAX_VALUE, "TRY"),
            Money(1L, "TRY"),
        )
    }
}
