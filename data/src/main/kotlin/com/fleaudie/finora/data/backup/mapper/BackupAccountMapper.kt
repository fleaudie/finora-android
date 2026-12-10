package com.fleaudie.finora.data.backup.mapper

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.data.backup.dto.BackupAccountDto

internal fun Account.toBackupDto(): BackupAccountDto =
    BackupAccountDto(
        id = id,
        name = name,
        type = type.name,
        openingBalance = openingBalance.toBackupDto(),
        createdAt = createdAt,
        updatedAt = updatedAt,
        isArchived = isArchived,
    )

internal fun BackupAccountDto.toDomain(): Account =
    Account(
        id = id,
        name = name,
        type = AccountType.valueOf(type),
        openingBalance = openingBalance.toDomain(),
        createdAt = createdAt,
        updatedAt = updatedAt,
        isArchived = isArchived,
    )
