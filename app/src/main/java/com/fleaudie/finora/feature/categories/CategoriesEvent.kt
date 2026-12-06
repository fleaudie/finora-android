package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType

sealed interface CategoriesEvent {
    data class TypeSelected(
        val type: CategoryType,
    ) : CategoriesEvent

    data class ArchivedFilterChanged(
        val showArchived: Boolean,
    ) : CategoriesEvent

    data object CreateClicked : CategoriesEvent

    data class EditClicked(
        val category: Category,
    ) : CategoriesEvent

    data object FormDismissed : CategoriesEvent

    data object SaveClicked : CategoriesEvent

    data class ArchiveStatusClicked(
        val category: Category,
    ) : CategoriesEvent

    data object ErrorDismissed : CategoriesEvent
}
