package com.fleaudie.finora.data.backup.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class BackupMoneyDto(
    val amountInMinorUnits: Long,
    val currencyCode: String,
)
