package com.fleaudie.finora.data.mapper

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.data.local.entity.CategoryEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryMapperTest {
    @Test
    fun `entity maps to domain model`() {
        assertEquals(createCategory(), createEntity().toDomain())
    }

    @Test
    fun `domain model maps to entity`() {
        assertEquals(createEntity(), createCategory().toEntity())
    }

    @Test
    fun `round trip preserves category values`() {
        val category = createCategory()

        assertEquals(category, category.toEntity().toDomain())
    }

    @Test(expected = IllegalArgumentException::class)
    fun `invalid category type is rejected`() {
        createEntity().copy(type = "INVALID").toDomain()
    }

    @Test(expected = IllegalArgumentException::class)
    fun `invalid category icon is rejected`() {
        createEntity().copy(icon = "INVALID").toDomain()
    }

    @Test(expected = IllegalArgumentException::class)
    fun `invalid category color is rejected`() {
        createEntity().copy(color = "INVALID").toDomain()
    }

    private fun createCategory(): Category =
        Category(
            id = "expense_food",
            name = "Food",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.FOOD,
            color = CategoryColor.ORANGE,
            createdAt = 1000L,
            updatedAt = 2000L,
            isDefault = true,
            isArchived = true,
        )

    private fun createEntity(): CategoryEntity =
        CategoryEntity(
            id = "expense_food",
            name = "Food",
            type = "EXPENSE",
            icon = "FOOD",
            color = "ORANGE",
            createdAt = 1000L,
            updatedAt = 2000L,
            isDefault = true,
            isArchived = true,
        )
}
