package com.fleaudie.finora.data.backup.mapper

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.data.backup.dto.BackupMoneyDto

internal fun Money.toBackupDto(): BackupMoneyDto =
    BackupMoneyDto(
        amountInMinorUnits = amountInMinorUnits,
        currencyCode = currencyCode,
    )

internal fun BackupMoneyDto.toDomain(): Money =
    Money(
        amountInMinorUnits = amountInMinorUnits,
        currencyCode = currencyCode,
    )
