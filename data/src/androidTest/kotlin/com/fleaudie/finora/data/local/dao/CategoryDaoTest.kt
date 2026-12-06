package com.fleaudie.finora.data.local.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.entity.CategoryEntity
import com.fleaudie.finora.data.local.seed.DefaultCategories
import com.fleaudie.finora.data.mapper.toEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CategoryDaoTest {
    private lateinit var database: FinoraDatabase
    private lateinit var categoryDao: CategoryDao

    @Before
    fun setUp() {
        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        database =
            Room
                .inMemoryDatabaseBuilder(
                    context,
                    FinoraDatabase::class.java,
                ).build()

        categoryDao = database.categoryDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun categoryCanBeInsertedAndRetrieved() =
        runTest {
            val category = createCategory()

            categoryDao.upsertCategory(category)

            assertEquals(
                category,
                categoryDao.getCategory(category.id),
            )
        }

    @Test
    fun existingCategoryCanBeUpdated() =
        runTest {
            val category = createCategory()

            categoryDao.upsertCategory(category)

            val updated =
                category.copy(
                    name = "Dining",
                    updatedAt = 2000L,
                )

            categoryDao.upsertCategory(updated)

            assertEquals(
                updated,
                categoryDao.getCategory(category.id),
            )
        }

    @Test
    fun unknownCategoryReturnsNull() =
        runTest {
            assertNull(
                categoryDao.getCategory("unknown"),
            )
        }

    @Test
    fun categoriesCanBeObserved() =
        runTest {
            val category = createCategory()

            categoryDao.upsertCategory(category)

            assertEquals(
                listOf(category),
                categoryDao.observeCategories().first(),
            )
        }

    @Test
    fun categoryTypeFilterReturnsOnlyMatchingCategories() =
        runTest {
            categoryDao.upsertCategory(
                createCategory(),
            )

            categoryDao.upsertCategory(
                createCategory(
                    id = "income_salary",
                    type = "INCOME",
                ),
            )

            val categories =
                categoryDao
                    .observeCategoriesByType("INCOME")
                    .first()

            assertEquals(1, categories.size)
            assertEquals("income_salary", categories.first().id)
        }

    @Test
    fun archivedCategoriesAreExcludedFromTypeFilter() =
        runTest {
            val category =
                createCategory().copy(isArchived = true)

            categoryDao.upsertCategory(category)

            assertTrue(
                categoryDao
                    .observeCategoriesByType("EXPENSE")
                    .first()
                    .isEmpty(),
            )
        }

    @Test
    fun categoryCanBeArchivedAndRestored() =
        runTest {
            val category = createCategory()

            categoryDao.upsertCategory(category)

            categoryDao.updateArchiveStatus(
                id = category.id,
                isArchived = true,
                updatedAt = 2000L,
            )

            val archived =
                requireNotNull(
                    categoryDao.getCategory(category.id),
                )

            assertTrue(archived.isArchived)
            assertEquals(2000L, archived.updatedAt)

            categoryDao.updateArchiveStatus(
                id = category.id,
                isArchived = false,
                updatedAt = 3000L,
            )

            val restored =
                requireNotNull(
                    categoryDao.getCategory(category.id),
                )

            assertFalse(restored.isArchived)
            assertEquals(3000L, restored.updatedAt)
        }

    @Test
    fun defaultCategoriesAreInsertedWithoutDuplicates() =
        runTest {
            val firstSeed =
                DefaultCategories.create(1000L).map { it.toEntity() }

            val secondSeed =
                DefaultCategories.create(2000L).map { it.toEntity() }

            categoryDao.insertDefaultCategories(firstSeed)
            categoryDao.insertDefaultCategories(secondSeed)

            val categories =
                categoryDao.observeCategories().first()

            assertEquals(16, categories.size)
            assertTrue(
                categories.all { it.createdAt == 1000L },
            )
        }

    @Test
    fun initializationPreservesEditedDefaultCategory() =
        runTest {
            val defaults =
                DefaultCategories.create(1000L).map { it.toEntity() }

            categoryDao.insertDefaultCategories(defaults)

            val original =
                requireNotNull(
                    categoryDao.getCategory("expense_food"),
                )

            val edited =
                original.copy(
                    name = "Restaurants",
                    color = "BLUE",
                    updatedAt = 2000L,
                )

            categoryDao.upsertCategory(edited)
            categoryDao.insertDefaultCategories(defaults)

            assertEquals(
                edited,
                categoryDao.getCategory(edited.id),
            )
        }

    @Test
    fun initializationPreservesArchivedDefaultCategory() =
        runTest {
            val defaults =
                DefaultCategories.create(1000L).map { it.toEntity() }

            categoryDao.insertDefaultCategories(defaults)

            categoryDao.updateArchiveStatus(
                id = "expense_food",
                isArchived = true,
                updatedAt = 2000L,
            )

            categoryDao.insertDefaultCategories(defaults)

            val category =
                requireNotNull(
                    categoryDao.getCategory("expense_food"),
                )

            assertTrue(category.isArchived)
            assertEquals(2000L, category.updatedAt)
        }

    private fun createCategory(
        id: String = "expense_food",
        type: String = "EXPENSE",
    ): CategoryEntity =
        CategoryEntity(
            id = id,
            name = "Food",
            type = type,
            icon = "FOOD",
            color = "ORANGE",
            createdAt = 1000L,
            updatedAt = 1000L,
        )
}
