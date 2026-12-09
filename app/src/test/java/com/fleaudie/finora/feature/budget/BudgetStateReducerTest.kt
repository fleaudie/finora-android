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

class BudgetStateReducerTest {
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

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = category.id,
            month = month,
            amount = Money(10_000L, "TRY"),
        )

    private val initialState =
        BudgetUiState(
            selectedMonth = month,
            categories = listOf(category),
            currencyCodes = listOf("TRY", "USD"),
            isLoading = false,
        )

    @Test
    fun `create action opens budget form`() {
        val result = openForm()

        assertNotNull(result.form)
        assertEquals(month, result.form?.month)
        assertEquals(category.id, result.form?.categoryId)
        assertFalse(requireNotNull(result.form).isEditing)
        assertTrue(result.hasOverlay)
    }

    @Test
    fun `create action uses default currency when none exist`() {
        val result =
            reduce(
                initialState.copy(currencyCodes = emptyList()),
                BudgetUiAction.OpenCreateForm,
            )

        assertEquals("TRY", result.form?.currencyCode)
    }

    @Test
    fun `create action is ignored during loading`() {
        val state = initialState.copy(isLoading = true)

        assertEquals(
            state,
            reduce(state, BudgetUiAction.OpenCreateForm),
        )
    }

    @Test
    fun `create action is ignored during saving`() {
        val state = initialState.copy(isSaving = true)

        assertEquals(
            state,
            reduce(state, BudgetUiAction.OpenCreateForm),
        )
    }

    @Test
    fun `create action is ignored after load failure`() {
        val state = initialState.copy(hasLoadError = true)

        assertEquals(
            state,
            reduce(state, BudgetUiAction.OpenCreateForm),
        )
    }

    @Test
    fun `edit action opens populated form`() {
        val result =
            reduce(
                initialState,
                BudgetUiAction.OpenEditForm(budget),
            )

        assertEquals(budget, result.form?.originalBudget)
        assertTrue(requireNotNull(result.form).isEditing)
        assertEquals(category.id, result.form?.categoryId)
    }

    @Test
    fun `budget from another month cannot be edited`() {
        val result =
            reduce(
                initialState,
                BudgetUiAction.OpenEditForm(
                    budget.copy(month = month.minusMonths(1)),
                ),
            )

        assertNull(result.form)
    }

    @Test
    fun `budget with archived category cannot be edited`() {
        val state =
            initialState.copy(
                categories =
                    listOf(category.copy(isArchived = true)),
            )

        val result =
            reduce(
                state,
                BudgetUiAction.OpenEditForm(budget),
            )

        assertNull(result.form)
    }

    @Test
    fun `close action dismisses form`() {
        val result =
            reduce(
                openForm(),
                BudgetUiAction.CloseForm,
            )

        assertNull(result.form)
        assertFalse(result.hasOverlay)
    }

    @Test
    fun `form cannot be closed while saving`() {
        val state = openForm().copy(isSaving = true)

        assertEquals(
            state,
            reduce(state, BudgetUiAction.CloseForm),
        )
    }

    @Test
    fun `category action updates selected category`() {
        val result =
            reduce(
                openForm(),
                BudgetUiAction.CategoryChanged("transport"),
            )

        assertEquals("transport", result.form?.categoryId)
    }

    @Test
    fun `amount action updates input`() {
        val result =
            reduce(
                openForm(),
                BudgetUiAction.AmountChanged("250.50"),
            )

        assertEquals("250.50", result.form?.amountInput)
    }

    @Test
    fun `currency change resets amount input`() {
        val state =
            reduce(
                openForm(),
                BudgetUiAction.AmountChanged("500"),
            )

        val result =
            reduce(
                state,
                BudgetUiAction.CurrencyChanged("USD"),
            )

        assertEquals("USD", result.form?.currencyCode)
        assertEquals("", result.form?.amountInput)
    }

    @Test
    fun `form changes clear validation and operation errors`() {
        val opened = openForm()

        val state =
            opened.copy(
                form =
                    requireNotNull(opened.form).copy(
                        hasValidationError = true,
                    ),
                hasOperationError = true,
            )

        val result =
            reduce(
                state,
                BudgetUiAction.AmountChanged("100"),
            )

        assertFalse(
            requireNotNull(result.form).hasValidationError,
        )
        assertFalse(result.hasOperationError)
    }

    @Test
    fun `form changes are ignored while saving`() {
        val state = openForm().copy(isSaving = true)

        assertEquals(
            state,
            reduce(
                state,
                BudgetUiAction.AmountChanged("999"),
            ),
        )
    }

    @Test
    fun `deletion request opens confirmation dialog`() {
        val result =
            reduce(
                initialState,
                BudgetUiAction.RequestDeletion(budget),
            )

        assertEquals(budget, result.pendingDeletion)
        assertTrue(result.hasOverlay)
    }

    @Test
    fun `cancel deletion dismisses confirmation dialog`() {
        val state =
            reduce(
                initialState,
                BudgetUiAction.RequestDeletion(budget),
            )

        val result =
            reduce(
                state,
                BudgetUiAction.CancelDeletion,
            )

        assertNull(result.pendingDeletion)
        assertFalse(result.hasOverlay)
    }

    @Test
    fun `deletion cannot be cancelled while deleting`() {
        val state =
            initialState.copy(
                pendingDeletion = budget,
                isDeleting = true,
            )

        assertEquals(
            state,
            reduce(state, BudgetUiAction.CancelDeletion),
        )
    }

    @Test
    fun `deletion request is ignored when form is open`() {
        val state = openForm()

        assertEquals(
            state,
            reduce(
                state,
                BudgetUiAction.RequestDeletion(budget),
            ),
        )
    }

    @Test
    fun `create request is ignored when deletion dialog is open`() {
        val state =
            initialState.copy(pendingDeletion = budget)

        assertEquals(
            state,
            reduce(state, BudgetUiAction.OpenCreateForm),
        )
    }

    @Test
    fun `dismiss error clears operation error`() {
        val state =
            initialState.copy(hasOperationError = true)

        val result =
            reduce(
                state,
                BudgetUiAction.DismissError,
            )

        assertFalse(result.hasOperationError)
    }

    @Test
    fun `view model actions do not modify reducer state`() {
        assertEquals(
            initialState,
            reduce(
                initialState,
                BudgetUiAction.NextMonth,
            ),
        )
    }

    private fun openForm(): BudgetUiState =
        reduce(
            initialState,
            BudgetUiAction.OpenCreateForm,
        )

    private fun reduce(
        state: BudgetUiState,
        action: BudgetUiAction,
    ): BudgetUiState = BudgetStateReducer.reduce(state, action)
}
