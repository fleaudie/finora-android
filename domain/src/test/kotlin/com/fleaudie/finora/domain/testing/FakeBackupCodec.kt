package com.fleaudie.finora.domain.testing

import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.domain.repository.BackupCodec

internal class FakeBackupCodec(
    var decodedBackup: FinancialBackup,
) : BackupCodec {
    var encodedContent = "encoded-backup"

    var lastEncodedBackup: FinancialBackup? = null
        private set

    var lastDecodedContent: String? = null
        private set

    var encodeCalls = 0
        private set

    var decodeCalls = 0
        private set

    var encodeFailure: Exception? = null
    var decodeFailure: Exception? = null

    override fun encode(backup: FinancialBackup): String {
        encodeCalls++
        lastEncodedBackup = backup

        encodeFailure?.let { throw it }

        return encodedContent
    }

    override fun decode(content: String): FinancialBackup {
        decodeCalls++
        lastDecodedContent = content

        decodeFailure?.let { throw it }

        return decodedBackup
    }
}
