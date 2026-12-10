package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.domain.repository.BackupCodec

internal class FakeBackupCodec(
    var decodedBackup: FinancialBackup,
) : BackupCodec {
    var encodedBackup: FinancialBackup? = null
        private set

    var encodeFailure: Exception? = null
    var decodeFailure: Exception? = null

    override fun encode(backup: FinancialBackup): String {
        encodeFailure?.let { throw it }

        encodedBackup = backup

        return "encoded-backup"
    }

    override fun decode(content: String): FinancialBackup {
        decodeFailure?.let { throw it }

        return decodedBackup
    }
}
