package com.fleaudie.finora.data.mapper

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.data.local.entity.AccountEntity

internal fun AccountEntity.toDomain(): Account =
    Account(
        id = id,
        name = name,
        type = AccountType.valueOf(type),
        openingBalance =
            Money(
                amountInMinorUnits = openingBalanceMinorUnits,
                currencyCode = currencyCode,
            ),
        createdAt = createdAt,
        updatedAt = updatedAt,
        isArchived = isArchived,
    )

internal fun Account.toEntity(): AccountEntity =
    AccountEntity(
        id = id,
        name = name,
        type = type.name,
        openingBalanceMinorUnits = openingBalance.amountInMinorUnits,
        currencyCode = openingBalance.currencyCode,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isArchived = isArchived,
    )
