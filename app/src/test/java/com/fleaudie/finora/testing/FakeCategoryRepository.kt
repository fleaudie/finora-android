package com.fleaudie.finora.testing

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

internal class FakeCategoryRepository : CategoryRepository {
    private val categories =
        MutableStateFlow<List<Category>>(emptyList())

    var shouldFailWrites = false
    var shouldFailInitialization = false

    var initializationCount = 0
        private set

    override fun observeCategories(): Flow<List<Category>> = categories

    override fun observeCategoriesByType(type: CategoryType): Flow<List<Category>> =
        categories.map { items ->
            items.filter {
                it.type == type && !it.isArchived
            }
        }

    override fun observeCategory(id: String): Flow<Category?> =
        categories.map { items ->
            items.find { it.id == id }
        }

    override suspend fun getCategory(id: String): Category? = categories.value.find { it.id == id }

    override suspend fun saveCategory(category: Category) {
        check(!shouldFailWrites)

        categories.update { items ->
            items.filterNot { it.id == category.id } + category
        }
    }

    override suspend fun archiveCategory(
        id: String,
        updatedAt: Long,
    ) {
        getCategory(id)?.let {
            saveCategory(
                it.copy(
                    isArchived = true,
                    updatedAt = updatedAt,
                ),
            )
        }
    }

    override suspend fun restoreCategory(
        id: String,
        updatedAt: Long,
    ) {
        getCategory(id)?.let {
            saveCategory(
                it.copy(
                    isArchived = false,
                    updatedAt = updatedAt,
                ),
            )
        }
    }

    override suspend fun initializeDefaultCategories() {
        initializationCount++
        check(!shouldFailInitialization)
    }
}
