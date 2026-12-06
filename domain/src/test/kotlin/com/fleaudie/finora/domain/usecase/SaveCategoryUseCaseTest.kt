package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.domain.testing.FakeCategoryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SaveCategoryUseCaseTest {
    private val repository = FakeCategoryRepository()
    private val useCase = SaveCategoryUseCase(repository)

    @Test
    fun `valid category is saved`() =
        runTest {
            val category = createCategory()

            useCase(category)

            assertEquals(category, repository.getCategory(category.id))
        }

    @Test
    fun `category name is trimmed before saving`() =
        runTest {
            val category = createCategory(name = "  Food  ")

            useCase(category)

            assertEquals(
                "Food",
                repository.getCategory(category.id)?.name,
            )
        }

    @Test
    fun `category name with maximum length is accepted`() =
        runTest {
            val name = "a".repeat(SaveCategoryUseCase.MAX_NAME_LENGTH)
            val category = createCategory(name = name)

            useCase(category)

            assertEquals(name, repository.getCategory(category.id)?.name)
        }

    @Test
    fun `category name exceeding maximum length is rejected`() =
        runTest {
            val category =
                createCategory(
                    name = "a".repeat(SaveCategoryUseCase.MAX_NAME_LENGTH + 1),
                )

            val result = runCatching { useCase(category) }

            assertEquals(
                IllegalArgumentException::class,
                result.exceptionOrNull()?.let { it::class },
            )
            assertNull(repository.getCategory(category.id))
        }

    @Test
    fun `existing category can be updated`() =
        runTest {
            val category = createCategory()

            useCase(category)

            val updatedCategory =
                category.copy(
                    name = "Dining",
                    icon = CategoryIcon.OTHER,
                    color = CategoryColor.BLUE,
                    updatedAt = 2000L,
                )

            useCase(updatedCategory)

            assertEquals(
                updatedCategory,
                repository.getCategory(category.id),
            )
        }

    @Test
    fun `existing category type cannot be changed`() =
        runTest {
            val category = createCategory()
            useCase(category)

            val result =
                runCatching {
                    useCase(category.copy(type = CategoryType.INCOME))
                }

            assertEquals(
                IllegalArgumentException::class,
                result.exceptionOrNull()?.let { it::class },
            )
            assertEquals(category, repository.getCategory(category.id))
        }

    @Test
    fun `existing category default status cannot be changed`() =
        runTest {
            val category = createCategory()
            useCase(category)

            val result =
                runCatching {
                    useCase(category.copy(isDefault = true))
                }

            assertEquals(
                IllegalArgumentException::class,
                result.exceptionOrNull()?.let { it::class },
            )
            assertEquals(category, repository.getCategory(category.id))
        }

    @Test(expected = IllegalStateException::class)
    fun `repository write failure is propagated`() =
        runTest {
            repository.shouldFailWrites = true

            useCase(createCategory())
        }

    private fun createCategory(name: String = "Food"): Category =
        Category(
            id = "category-1",
            name = name,
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.FOOD,
            color = CategoryColor.ORANGE,
            createdAt = 1000L,
            updatedAt = 1000L,
        )
}
