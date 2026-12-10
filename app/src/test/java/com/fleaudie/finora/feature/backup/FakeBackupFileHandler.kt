package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.feature.backup.file.BackupFileHandler

internal class FakeBackupFileHandler : BackupFileHandler {
    var readContent = "encoded-backup"

    var writtenContent: String? = null
        private set

    var readCalls = 0
        private set

    var writeCalls = 0
        private set

    var readFailure: Exception? = null
    var writeFailure: Exception? = null

    override suspend fun read(uri: String): String {
        readCalls++

        readFailure?.let { throw it }

        return readContent
    }

    override suspend fun write(
        uri: String,
        content: String,
    ) {
        writeCalls++

        writeFailure?.let { throw it }

        writtenContent = content
    }
}
