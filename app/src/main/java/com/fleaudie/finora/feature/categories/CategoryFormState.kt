package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.domain.usecase.SaveCategoryUseCase
import java.util.UUID

data class CategoryFormState(
    val originalCategory: Category? = null,
    val name: String = "",
    val type: CategoryType = CategoryType.EXPENSE,
    val icon: CategoryIcon = CategoryIcon.OTHER,
    val color: CategoryColor = CategoryColor.GREEN,
    val hasValidationError: Boolean = false,
)

internal fun CategoryFormState.toCategory(): Category? {
    val trimmedName = name.trim()

    if (
        trimmedName.isEmpty() ||
        trimmedName.length > SaveCategoryUseCase.MAX_NAME_LENGTH
    ) {
        return null
    }

    val now = System.currentTimeMillis()

    return Category(
        id = originalCategory?.id ?: UUID.randomUUID().toString(),
        name = trimmedName,
        type = originalCategory?.type ?: type,
        icon = icon,
        color = color,
        createdAt = originalCategory?.createdAt ?: now,
        updatedAt = now,
        isDefault = originalCategory?.isDefault ?: false,
        isArchived = originalCategory?.isArchived ?: false,
    )
}

internal fun Category.toFormState(): CategoryFormState =
    CategoryFormState(
        originalCategory = this,
        name = name,
        type = type,
        icon = icon,
        color = color,
    )
