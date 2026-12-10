package com.fleaudie.finora.feature.backup.file

interface BackupFileHandler {
    suspend fun read(uri: String): String

    suspend fun write(
        uri: String,
        content: String,
    )
}
