package com.fleaudie.finora.core.model

data class FinancialBackup(
    val format: String,
    val version: Int,
    val createdAt: Long,
    val data: FinancialBackupData,
)
