package com.fleaudie.finora.data.local.seed

import com.fleaudie.finora.core.model.CategoryType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultCategoriesTest {
    private val categories = DefaultCategories.create(1000L)

    @Test
    fun `sixteen default categories are created`() {
        assertEquals(16, categories.size)
    }

    @Test
    fun `five income categories are created`() {
        assertEquals(
            5,
            categories.count { it.type == CategoryType.INCOME },
        )
    }

    @Test
    fun `eleven expense categories are created`() {
        assertEquals(
            11,
            categories.count { it.type == CategoryType.EXPENSE },
        )
    }

    @Test
    fun `all category ids are unique`() {
        val ids = categories.map { it.id }

        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `all categories are marked as default`() {
        assertTrue(categories.all { it.isDefault })
    }

    @Test
    fun `all categories are initially active`() {
        assertTrue(categories.none { it.isArchived })
    }

    @Test
    fun `all categories use provided timestamp`() {
        assertTrue(
            categories.all {
                it.createdAt == 1000L && it.updatedAt == 1000L
            },
        )
    }

    @Test
    fun `category ids remain stable across initializations`() {
        val firstIds = categories.map { it.id }
        val secondIds =
            DefaultCategories.create(2000L).map { it.id }

        assertEquals(firstIds, secondIds)
    }
}
