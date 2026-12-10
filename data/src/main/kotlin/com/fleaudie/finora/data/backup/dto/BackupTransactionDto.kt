package com.fleaudie.finora.data.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BackupTransactionDto(
    val id: String,
    val type: String,
    val amount: BackupMoneyDto,
    val accountId: String,
    val categoryId: String?,
    val destinationAccountId: String?,
    val note: String,
    val occurredAt: Long,
    val createdAt: Long,
    val updatedAt: Long,
)
