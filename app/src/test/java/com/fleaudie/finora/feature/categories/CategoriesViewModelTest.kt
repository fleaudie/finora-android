package com.fleaudie.finora.feature.categories

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.domain.usecase.SaveCategoryUseCase
import com.fleaudie.finora.testing.FakeCategoryRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeCategoryRepository
    private lateinit var viewModel: CategoriesViewModel

    @Before
    fun setUp() {
        repository = FakeCategoryRepository()

        viewModel =
            CategoriesViewModel(
                repository = repository,
                saveCategoryUseCase = SaveCategoryUseCase(repository),
            )
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `initial loading completes`() =
        runTest {
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `repository categories are reflected in ui state`() =
        runTest {
            val category = createCategory()

            repository.saveCategory(category)
            advanceUntilIdle()

            assertEquals(
                listOf(category),
                viewModel.uiState.value.categories,
            )
        }

    @Test
    fun `type selection updates selected filter`() =
        runTest {
            viewModel.onEvent(
                CategoriesEvent.TypeSelected(CategoryType.INCOME),
            )

            assertEquals(
                CategoryType.INCOME,
                viewModel.uiState.value.selectedType,
            )
        }

    @Test
    fun `archived selection updates filter`() =
        runTest {
            viewModel.onEvent(
                CategoriesEvent.ArchivedFilterChanged(true),
            )

            assertTrue(viewModel.uiState.value.showArchived)
        }

    @Test
    fun `create form uses selected category type`() =
        runTest {
            viewModel.onEvent(
                CategoriesEvent.TypeSelected(CategoryType.INCOME),
            )
            viewModel.onEvent(CategoriesEvent.CreateClicked)

            assertEquals(
                CategoryType.INCOME,
                viewModel.formState.value?.type,
            )
        }

    @Test
    fun `valid category is saved and form is closed`() =
        runTest {
            viewModel.onEvent(CategoriesEvent.CreateClicked)

            viewModel.onFormEvent(
                CategoryFormEvent.NameChanged("Travel"),
            )

            viewModel.onEvent(CategoriesEvent.SaveClicked)
            advanceUntilIdle()

            val categories = viewModel.uiState.value.categories

            assertEquals(1, categories.size)
            assertEquals("Travel", categories.first().name)
            assertNull(viewModel.formState.value)
            assertFalse(viewModel.uiState.value.isSaving)
        }

    @Test
    fun `invalid form displays validation error`() =
        runTest {
            viewModel.onEvent(CategoriesEvent.CreateClicked)
            viewModel.onEvent(CategoriesEvent.SaveClicked)

            assertTrue(
                viewModel.formState.value?.hasValidationError == true,
            )
            assertTrue(
                viewModel.uiState.value.categories
                    .isEmpty(),
            )
        }

    @Test
    fun `existing category can be edited`() =
        runTest {
            val category = createCategory()

            repository.saveCategory(category)
            advanceUntilIdle()

            viewModel.onEvent(
                CategoriesEvent.EditClicked(category),
            )

            viewModel.onFormEvent(
                CategoryFormEvent.NameChanged("Dining"),
            )

            viewModel.onEvent(CategoriesEvent.SaveClicked)
            advanceUntilIdle()

            assertEquals(
                "Dining",
                repository.getCategory(category.id)?.name,
            )
            assertNull(viewModel.formState.value)
        }

    @Test
    fun `category can be archived`() =
        runTest {
            val category = createCategory()

            repository.saveCategory(category)
            advanceUntilIdle()

            viewModel.onEvent(
                CategoriesEvent.ArchiveStatusClicked(category),
            )
            advanceUntilIdle()

            assertTrue(
                repository.getCategory(category.id)?.isArchived == true,
            )
            assertTrue(
                viewModel.uiState.value.visibleCategories
                    .isEmpty(),
            )
        }

    @Test
    fun `archived category can be restored`() =
        runTest {
            val category =
                createCategory().copy(isArchived = true)

            repository.saveCategory(category)
            advanceUntilIdle()

            viewModel.onEvent(
                CategoriesEvent.ArchiveStatusClicked(category),
            )
            advanceUntilIdle()

            assertFalse(
                requireNotNull(
                    repository.getCategory(category.id),
                ).isArchived,
            )
        }

    @Test
    fun `write failure preserves form and exposes error`() =
        runTest {
            repository.shouldFailWrites = true

            viewModel.onEvent(CategoriesEvent.CreateClicked)

            viewModel.onFormEvent(
                CategoryFormEvent.NameChanged("Travel"),
            )

            viewModel.onEvent(CategoriesEvent.SaveClicked)
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.hasError)
            assertFalse(viewModel.uiState.value.isSaving)
            assertNotNull(viewModel.formState.value)
            assertTrue(
                viewModel.uiState.value.categories
                    .isEmpty(),
            )
        }

    @Test
    fun `form can be dismissed without saving`() =
        runTest {
            viewModel.onEvent(CategoriesEvent.CreateClicked)
            viewModel.onEvent(CategoriesEvent.FormDismissed)

            assertNull(viewModel.formState.value)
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
        )
}
