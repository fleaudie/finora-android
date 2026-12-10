package com.fleaudie.finora.data.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BackupCategoryDto(
    val id: String,
    val name: String,
    val type: String,
    val icon: String,
    val color: String,
    val createdAt: Long,
    val updatedAt: Long,
    val isDefault: Boolean,
    val isArchived: Boolean,
)
