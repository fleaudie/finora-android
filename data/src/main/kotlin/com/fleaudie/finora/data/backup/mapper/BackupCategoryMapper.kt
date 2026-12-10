package com.fleaudie.finora.data.backup.mapper

import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.data.backup.dto.BackupCategoryDto

internal fun Category.toBackupDto(): BackupCategoryDto =
    BackupCategoryDto(
        id = id,
        name = name,
        type = type.name,
        icon = icon.name,
        color = color.name,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isDefault = isDefault,
        isArchived = isArchived,
    )

internal fun BackupCategoryDto.toDomain(): Category =
    Category(
        id = id,
        name = name,
        type = CategoryType.valueOf(type),
        icon = CategoryIcon.valueOf(icon),
        color = CategoryColor.valueOf(color),
        createdAt = createdAt,
        updatedAt = updatedAt,
        isDefault = isDefault,
        isArchived = isArchived,
    )
