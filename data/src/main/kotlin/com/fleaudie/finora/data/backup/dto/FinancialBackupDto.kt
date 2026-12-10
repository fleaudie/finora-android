package com.fleaudie.finora.data.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class FinancialBackupDto(
    val format: String,
    val version: Int,
    val createdAt: Long,
    val data: BackupDataDto,
)
