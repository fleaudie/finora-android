package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoriesUiStateTest {
    private val state =
        CategoriesUiState(
            categories =
                listOf(
                    createCategory("salary", CategoryType.INCOME),
                    createCategory("food", CategoryType.EXPENSE),
                    createCategory("shopping", CategoryType.EXPENSE),
                    createCategory("gift", CategoryType.INCOME, true),
                    createCategory("travel", CategoryType.EXPENSE, true),
                ),
        )

    @Test
    fun `expense filter returns active expense categories`() {
        assertEquals(
            listOf("food", "shopping"),
            state.visibleCategories.map { it.id },
        )
    }

    @Test
    fun `income filter returns active income categories`() {
        val filtered = state.copy(selectedType = CategoryType.INCOME)

        assertEquals(
            listOf("salary"),
            filtered.visibleCategories.map { it.id },
        )
    }

    @Test
    fun `archived expense filter returns archived expenses`() {
        val filtered = state.copy(showArchived = true)

        assertEquals(
            listOf("travel"),
            filtered.visibleCategories.map { it.id },
        )
    }

    @Test
    fun `archived income filter returns archived income categories`() {
        val filtered =
            state.copy(
                selectedType = CategoryType.INCOME,
                showArchived = true,
            )

        assertEquals(
            listOf("gift"),
            filtered.visibleCategories.map { it.id },
        )
    }

    @Test
    fun `income count excludes archived categories`() {
        assertEquals(1, state.activeIncomeCount)
    }

    @Test
    fun `expense count excludes archived categories`() {
        assertEquals(2, state.activeExpenseCount)
    }

    @Test
    fun `empty state has no visible categories`() {
        assertTrue(CategoriesUiState().visibleCategories.isEmpty())
    }

    private fun createCategory(
        id: String,
        type: CategoryType,
        isArchived: Boolean = false,
    ): Category =
        Category(
            id = id,
            name = id,
            type = type,
            icon = CategoryIcon.OTHER,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
            isArchived = isArchived,
        )
}
