package com.fleaudie.finora.data.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BackupAccountDto(
    val id: String,
    val name: String,
    val type: String,
    val openingBalance: BackupMoneyDto,
    val createdAt: Long,
    val updatedAt: Long,
    val isArchived: Boolean,
)
