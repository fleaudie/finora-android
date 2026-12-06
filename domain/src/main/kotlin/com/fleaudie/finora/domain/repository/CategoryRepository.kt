package com.fleaudie.finora.domain.repository

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun observeCategories(): Flow<List<Category>>

    fun observeCategoriesByType(type: CategoryType): Flow<List<Category>>

    fun observeCategory(id: String): Flow<Category?>

    suspend fun getCategory(id: String): Category?

    suspend fun saveCategory(category: Category)

    suspend fun archiveCategory(
        id: String,
        updatedAt: Long,
    )

    suspend fun restoreCategory(
        id: String,
        updatedAt: Long,
    )

    suspend fun initializeDefaultCategories()
}
