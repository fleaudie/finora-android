package com.fleaudie.finora.data.backup.mapper

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.data.backup.dto.BackupBudgetDto
import java.time.YearMonth

internal fun Budget.toBackupDto(): BackupBudgetDto =
    BackupBudgetDto(
        id = id,
        categoryId = categoryId,
        month = month.toString(),
        amount = amount.toBackupDto(),
    )

internal fun BackupBudgetDto.toDomain(): Budget =
    Budget(
        id = id,
        categoryId = categoryId,
        month = YearMonth.parse(month),
        amount = amount.toDomain(),
    )
