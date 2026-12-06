package com.fleaudie.finora.feature.categories

import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType

sealed interface CategoryFormEvent {
    data class NameChanged(
        val name: String,
    ) : CategoryFormEvent

    data class TypeChanged(
        val type: CategoryType,
    ) : CategoryFormEvent

    data class IconChanged(
        val icon: CategoryIcon,
    ) : CategoryFormEvent

    data class ColorChanged(
        val color: CategoryColor,
    ) : CategoryFormEvent
}
