package com.fleaudie.finora.domain.repository

import com.fleaudie.finora.core.model.FinancialBackup

interface BackupCodec {
    fun encode(backup: FinancialBackup): String

    fun decode(content: String): FinancialBackup
}
