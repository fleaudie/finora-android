package com.fleaudie.finora.data.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BackupBudgetDto(
    val id: String,
    val categoryId: String,
    val month: String,
    val amount: BackupMoneyDto,
)
