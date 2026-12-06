package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType

data class CategoriesUiState(
    val categories: List<Category> = emptyList(),
    val selectedType: CategoryType = CategoryType.EXPENSE,
    val showArchived: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val hasError: Boolean = false,
) {
    val visibleCategories: List<Category>
        get() =
            categories.filter {
                it.type == selectedType &&
                    it.isArchived == showArchived
            }

    val activeIncomeCount: Int
        get() =
            categories.count {
                it.type == CategoryType.INCOME &&
                    !it.isArchived
            }

    val activeExpenseCount: Int
        get() =
            categories.count {
                it.type == CategoryType.EXPENSE &&
                    !it.isArchived
            }
}
