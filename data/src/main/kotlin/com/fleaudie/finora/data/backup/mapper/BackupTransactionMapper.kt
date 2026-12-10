package com.fleaudie.finora.data.backup.mapper

import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.data.backup.dto.BackupTransactionDto

internal fun Transaction.toBackupDto(): BackupTransactionDto =
    BackupTransactionDto(
        id = id,
        type = type.name,
        amount = amount.toBackupDto(),
        accountId = accountId,
        categoryId = categoryId,
        destinationAccountId = destinationAccountId,
        note = note,
        occurredAt = occurredAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

internal fun BackupTransactionDto.toDomain(): Transaction =
    Transaction(
        id = id,
        type = TransactionType.valueOf(type),
        amount = amount.toDomain(),
        accountId = accountId,
        categoryId = categoryId,
        destinationAccountId = destinationAccountId,
        note = note,
        occurredAt = occurredAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
