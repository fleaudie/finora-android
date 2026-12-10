package com.fleaudie.finora.data.backup.mapper

import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.data.backup.dto.BackupDataDto
import com.fleaudie.finora.data.backup.dto.FinancialBackupDto

internal fun FinancialBackup.toBackupDto(): FinancialBackupDto =
    FinancialBackupDto(
        format = format,
        version = version,
        createdAt = createdAt,
        data =
            BackupDataDto(
                accounts = data.accounts.map { it.toBackupDto() },
                categories = data.categories.map { it.toBackupDto() },
                transactions = data.transactions.map { it.toBackupDto() },
                budgets = data.budgets.map { it.toBackupDto() },
            ),
    )

internal fun FinancialBackupDto.toDomain(): FinancialBackup =
    FinancialBackup(
        format = format,
        version = version,
        createdAt = createdAt,
        data =
            FinancialBackupData(
                accounts = data.accounts.map { it.toDomain() },
                categories = data.categories.map { it.toDomain() },
                transactions = data.transactions.map { it.toDomain() },
                budgets = data.budgets.map { it.toDomain() },
            ),
    )
