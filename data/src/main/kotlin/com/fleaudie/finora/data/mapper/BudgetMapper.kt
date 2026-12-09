package com.fleaudie.finora.data.mapper

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.data.local.entity.BudgetEntity
import java.time.YearMonth

internal fun BudgetEntity.toDomain(): Budget =
    Budget(
        id = id,
        categoryId = categoryId,
        month = YearMonth.parse(yearMonth),
        amount =
            Money(
                amountInMinorUnits = amountMinorUnits,
                currencyCode = currencyCode,
            ),
    )

internal fun Budget.toEntity(): BudgetEntity =
    BudgetEntity(
        id = id,
        categoryId = categoryId,
        yearMonth = month.toString(),
        amountMinorUnits = amount.amountInMinorUnits,
        currencyCode = amount.currencyCode,
    )
