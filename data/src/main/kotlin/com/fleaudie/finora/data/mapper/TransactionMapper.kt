package com.fleaudie.finora.data.mapper

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.data.local.entity.TransactionEntity

internal fun TransactionEntity.toDomain(): Transaction =
    Transaction(
        id = id,
        type = TransactionType.valueOf(type),
        amount =
            Money(
                amountInMinorUnits = amountMinorUnits,
                currencyCode = currencyCode,
            ),
        accountId = accountId,
        categoryId = categoryId,
        destinationAccountId = destinationAccountId,
        note = note,
        occurredAt = occurredAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

internal fun Transaction.toEntity(): TransactionEntity =
    TransactionEntity(
        id = id,
        type = type.name,
        amountMinorUnits = amount.amountInMinorUnits,
        currencyCode = amount.currencyCode,
        accountId = accountId,
        categoryId = categoryId,
        destinationAccountId = destinationAccountId,
        note = note,
        occurredAt = occurredAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
