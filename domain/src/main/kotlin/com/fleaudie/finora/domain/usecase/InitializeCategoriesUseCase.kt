package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.domain.repository.CategoryRepository

class InitializeCategoriesUseCase(
    private val repository: CategoryRepository,
) {
    suspend operator fun invoke() {
        repository.initializeDefaultCategories()
    }
}
