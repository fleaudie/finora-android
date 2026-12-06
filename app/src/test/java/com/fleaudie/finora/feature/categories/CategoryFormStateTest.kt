package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.domain.usecase.SaveCategoryUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryFormStateTest {
    @Test
    fun `valid form creates category`() {
        val state =
            CategoryFormState(
                name = "Travel",
                type = CategoryType.EXPENSE,
                icon = CategoryIcon.TRAVEL,
                color = CategoryColor.BLUE,
            )

        val category = requireNotNull(state.toCategory())

        assertEquals("Travel", category.name)
        assertEquals(CategoryType.EXPENSE, category.type)
        assertEquals(CategoryIcon.TRAVEL, category.icon)
        assertEquals(CategoryColor.BLUE, category.color)
        assertTrue(category.id.isNotBlank())
        assertFalse(category.isDefault)
        assertFalse(category.isArchived)
    }

    @Test
    fun `blank name returns null`() {
        assertNull(CategoryFormState(name = " ").toCategory())
    }

    @Test
    fun `name exceeding maximum length returns null`() {
        val state =
            CategoryFormState(
                name = "a".repeat(SaveCategoryUseCase.MAX_NAME_LENGTH + 1),
            )

        assertNull(state.toCategory())
    }

    @Test
    fun `maximum length name is accepted`() {
        val state =
            CategoryFormState(
                name = "a".repeat(SaveCategoryUseCase.MAX_NAME_LENGTH),
            )

        assertNotNull(state.toCategory())
    }

    @Test
    fun `category name is trimmed`() {
        val category =
            CategoryFormState(name = "  Travel  ").toCategory()

        assertEquals("Travel", category?.name)
    }

    @Test
    fun `new categories receive unique ids`() {
        val state = CategoryFormState(name = "Travel")

        val first = requireNotNull(state.toCategory())
        val second = requireNotNull(state.toCategory())

        assertNotEquals(first.id, second.id)
    }

    @Test
    fun `editing preserves original category metadata`() {
        val original = createCategory()

        val updated =
            requireNotNull(
                original
                    .toFormState()
                    .copy(name = "Dining")
                    .toCategory(),
            )

        assertEquals(original.id, updated.id)
        assertEquals(original.createdAt, updated.createdAt)
        assertEquals(original.type, updated.type)
        assertEquals(original.isDefault, updated.isDefault)
        assertEquals(original.isArchived, updated.isArchived)
        assertEquals("Dining", updated.name)
    }

    @Test
    fun `category maps to edit form`() {
        val category = createCategory()
        val form = category.toFormState()

        assertEquals(category, form.originalCategory)
        assertEquals(category.name, form.name)
        assertEquals(category.type, form.type)
        assertEquals(category.icon, form.icon)
        assertEquals(category.color, form.color)
    }

    private fun createCategory(): Category =
        Category(
            id = "expense_food",
            name = "Food",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.FOOD,
            color = CategoryColor.ORANGE,
            createdAt = 1000L,
            updatedAt = 1000L,
            isDefault = true,
            isArchived = true,
        )
}
