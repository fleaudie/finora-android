package com.fleaudie.finora.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CategoryTest {
    @Test
    fun `category is created with valid values`() {
        val category = createCategory()

        assertEquals("category-1", category.id)
        assertEquals("Food", category.name)
        assertEquals(CategoryType.EXPENSE, category.type)
        assertEquals(CategoryIcon.FOOD, category.icon)
        assertEquals(CategoryColor.ORANGE, category.color)
    }

    @Test
    fun `category is active by default`() {
        assertFalse(createCategory().isArchived)
    }

    @Test
    fun `category is custom by default`() {
        assertFalse(createCategory().isDefault)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank category id is rejected`() {
        createCategory(id = " ")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank category name is rejected`() {
        createCategory(name = " ")
    }

    private fun createCategory(
        id: String = "category-1",
        name: String = "Food",
    ): Category =
        Category(
            id = id,
            name = name,
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.FOOD,
            color = CategoryColor.ORANGE,
            createdAt = 1000L,
            updatedAt = 1000L,
        )
}
