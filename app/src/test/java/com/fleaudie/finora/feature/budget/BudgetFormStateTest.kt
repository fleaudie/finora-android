package com.fleaudie.finora.feature.budget

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class BudgetFormStateTest {
    private val month = YearMonth.of(2026, 12)

    private val category =
        Category(
            id = "food",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val form =
        BudgetFormState(
            month = month,
            categoryId = category.id,
            currencyCode = "TRY",
            amountInput = "1500.50",
        )

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = category.id,
            month = month,
            amount = Money(150_050L, "TRY"),
        )

    @Test
    fun `valid form creates budget`() {
        val result = form.toBudget(listOf(category))

        assertNotNull(result)

        val created = requireNotNull(result)

        assertTrue(created.id.isNotBlank())
        assertEquals(category.id, created.categoryId)
        assertEquals(month, created.month)
        assertEquals(Money(150_050L, "TRY"), created.amount)
    }

    @Test
    fun `new budgets receive unique identifiers`() {
        val first =
            requireNotNull(form.toBudget(listOf(category)))

        val second =
            requireNotNull(form.toBudget(listOf(category)))

        assertTrue(first.id != second.id)
    }

    @Test
    fun `new form is not editing`() {
        assertFalse(form.isEditing)
    }

    @Test
    fun `editing form preserves original identifier`() {
        val editingForm =
            budget.toFormState().copy(
                amountInput = "2000.00",
            )

        val result =
            requireNotNull(
                editingForm.toBudget(listOf(category)),
            )

        assertTrue(editingForm.isEditing)
        assertEquals(budget.id, result.id)
        assertEquals(Money(200_000L, "TRY"), result.amount)
    }

    @Test
    fun `budget is converted to populated form`() {
        val result = budget.toFormState()

        assertEquals(budget, result.originalBudget)
        assertEquals(budget.categoryId, result.categoryId)
        assertEquals(budget.month, result.month)
        assertEquals("TRY", result.currencyCode)
        assertTrue(result.isEditing)
        assertFalse(result.hasValidationError)

        assertEquals(
            budget,
            result.toBudget(listOf(category)),
        )
    }

    @Test
    fun `missing category selection is rejected`() {
        assertNull(
            form
                .copy(categoryId = null)
                .toBudget(listOf(category)),
        )
    }

    @Test
    fun `unknown category is rejected`() {
        assertNull(
            form
                .copy(categoryId = "unknown")
                .toBudget(listOf(category)),
        )
    }

    @Test
    fun `income category is rejected`() {
        assertNull(
            form.toBudget(
                listOf(
                    category.copy(type = CategoryType.INCOME),
                ),
            ),
        )
    }

    @Test
    fun `archived category is rejected`() {
        assertNull(
            form.toBudget(
                listOf(
                    category.copy(isArchived = true),
                ),
            ),
        )
    }

    @Test
    fun `empty amount is rejected`() {
        assertInvalidAmount("")
    }

    @Test
    fun `zero amount is rejected`() {
        assertInvalidAmount("0")
    }

    @Test
    fun `negative amount is rejected`() {
        assertInvalidAmount("-100")
    }

    @Test
    fun `non numeric amount is rejected`() {
        assertInvalidAmount("invalid")
    }

    @Test
    fun `excessive decimal precision is rejected`() {
        assertInvalidAmount("100.001")
    }

    @Test
    fun `amount exceeding long range is rejected`() {
        assertInvalidAmount("999999999999999999999999")
    }

    @Test
    fun `comma decimal separator is supported`() {
        val result =
            form
                .copy(amountInput = "1500,50")
                .toBudget(listOf(category))

        assertEquals(
            Money(150_050L, "TRY"),
            result?.amount,
        )
    }

    @Test
    fun `selected currency is preserved`() {
        val result =
            form
                .copy(
                    currencyCode = "USD",
                    amountInput = "25.50",
                ).toBudget(listOf(category))

        assertEquals(
            Money(2_550L, "USD"),
            result?.amount,
        )
    }

    private fun assertInvalidAmount(input: String) {
        assertNull(
            form
                .copy(amountInput = input)
                .toBudget(listOf(category)),
        )
    }
}
