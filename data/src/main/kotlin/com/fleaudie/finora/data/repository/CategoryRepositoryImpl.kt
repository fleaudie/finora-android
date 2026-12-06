package com.fleaudie.finora.data.repository

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.data.local.dao.CategoryDao
import com.fleaudie.finora.data.local.seed.DefaultCategories
import com.fleaudie.finora.data.mapper.toDomain
import com.fleaudie.finora.data.mapper.toEntity
import com.fleaudie.finora.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class CategoryRepositoryImpl
    @Inject
    constructor(
        private val categoryDao: CategoryDao,
    ) : CategoryRepository {
        override fun observeCategories(): Flow<List<Category>> =
            categoryDao.observeCategories().map { entities ->
                entities.map { it.toDomain() }
            }

        override fun observeCategoriesByType(type: CategoryType): Flow<List<Category>> =
            categoryDao.observeCategoriesByType(type.name).map { entities ->
                entities.map { it.toDomain() }
            }

        override fun observeCategory(id: String): Flow<Category?> =
            categoryDao.observeCategory(id).map { entity ->
                entity?.toDomain()
            }

        override suspend fun getCategory(id: String): Category? = categoryDao.getCategory(id)?.toDomain()

        override suspend fun saveCategory(category: Category) {
            categoryDao.upsertCategory(category.toEntity())
        }

        override suspend fun archiveCategory(
            id: String,
            updatedAt: Long,
        ) {
            categoryDao.updateArchiveStatus(
                id = id,
                isArchived = true,
                updatedAt = updatedAt,
            )
        }

        override suspend fun restoreCategory(
            id: String,
            updatedAt: Long,
        ) {
            categoryDao.updateArchiveStatus(
                id = id,
                isArchived = false,
                updatedAt = updatedAt,
            )
        }

        override suspend fun initializeDefaultCategories() {
            val categories =
                DefaultCategories
                    .create(System.currentTimeMillis())
                    .map { it.toEntity() }

            categoryDao.insertDefaultCategories(categories)
        }
    }
