package com.fleaudie.finora.feature.backup.file

import java.io.IOException

sealed class BackupFileException(
    message: String,
) : IOException(message) {
    class FileTooLarge : BackupFileException("Backup file exceeds maximum size.")

    class CannotOpenFile : BackupFileException("Cannot open backup file.")

    class EmptyFile : BackupFileException("Backup file is empty.")
}
