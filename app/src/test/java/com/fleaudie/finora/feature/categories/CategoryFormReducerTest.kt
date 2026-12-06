package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CategoryFormReducerTest {
    @Test
    fun `name event updates category name`() {
        val state =
            CategoryFormState().reduce(
                CategoryFormEvent.NameChanged("Shopping"),
            )

        assertEquals("Shopping", state.name)
    }

    @Test
    fun `type event updates new category type`() {
        val state =
            CategoryFormState().reduce(
                CategoryFormEvent.TypeChanged(CategoryType.INCOME),
            )

        assertEquals(CategoryType.INCOME, state.type)
    }

    @Test
    fun `type event does not change existing category type`() {
        val category =
            Category(
                id = "category-1",
                name = "Food",
                type = CategoryType.EXPENSE,
                icon = CategoryIcon.FOOD,
                color = CategoryColor.ORANGE,
                createdAt = 1000L,
                updatedAt = 1000L,
            )

        val state =
            category.toFormState().reduce(
                CategoryFormEvent.TypeChanged(CategoryType.INCOME),
            )

        assertEquals(CategoryType.EXPENSE, state.type)
    }

    @Test
    fun `icon event updates selected icon`() {
        val state =
            CategoryFormState().reduce(
                CategoryFormEvent.IconChanged(CategoryIcon.PETS),
            )

        assertEquals(CategoryIcon.PETS, state.icon)
    }

    @Test
    fun `color event updates selected color`() {
        val state =
            CategoryFormState().reduce(
                CategoryFormEvent.ColorChanged(CategoryColor.PINK),
            )

        assertEquals(CategoryColor.PINK, state.color)
    }

    @Test
    fun `form event clears validation error`() {
        val state =
            CategoryFormState(hasValidationError = true).reduce(
                CategoryFormEvent.NameChanged("Food"),
            )

        assertFalse(state.hasValidationError)
    }
}
