package com.fleaudie.finora.core.model

data class Category(
    val id: String,
    val name: String,
    val type: CategoryType,
    val icon: CategoryIcon,
    val color: CategoryColor,
    val createdAt: Long,
    val updatedAt: Long,
    val isDefault: Boolean = false,
    val isArchived: Boolean = false,
) {
    init {
        require(id.isNotBlank()) {
            "Category ID must not be blank."
        }

        require(name.isNotBlank()) {
            "Category name must not be blank."
        }
    }
}
