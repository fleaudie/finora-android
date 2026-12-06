package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.domain.repository.CategoryRepository

class SaveCategoryUseCase(
    private val repository: CategoryRepository,
) {
    suspend operator fun invoke(category: Category) {
        val name = category.name.trim()

        require(name.isNotEmpty()) {
            "Category name must not be blank."
        }

        require(name.length <= MAX_NAME_LENGTH) {
            "Category name must not exceed $MAX_NAME_LENGTH characters."
        }

        val existingCategory = repository.getCategory(category.id)

        if (existingCategory != null) {
            require(existingCategory.type == category.type) {
                "Category type cannot be changed."
            }

            require(existingCategory.isDefault == category.isDefault) {
                "Default category status cannot be changed."
            }
        }

        repository.saveCategory(
            category.copy(name = name),
        )
    }

    companion object {
        const val MAX_NAME_LENGTH = 50
    }
}
