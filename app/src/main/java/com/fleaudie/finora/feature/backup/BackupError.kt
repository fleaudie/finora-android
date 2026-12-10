package com.fleaudie.finora.feature.backup

enum class BackupError {
    CREATE_FAILED,
    WRITE_FAILED,
    READ_FAILED,
    FILE_TOO_LARGE,
    EMPTY_FILE,
    INVALID_BACKUP,
    RESTORE_FAILED,
}
