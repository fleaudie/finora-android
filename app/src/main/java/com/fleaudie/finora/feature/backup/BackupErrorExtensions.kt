package com.fleaudie.finora.feature.backup

import androidx.annotation.StringRes
import com.fleaudie.finora.R

@StringRes
internal fun BackupError.toMessageRes(): Int =
    when (this) {
        BackupError.CREATE_FAILED ->
            R.string.backup_error_create

        BackupError.WRITE_FAILED ->
            R.string.backup_error_write

        BackupError.READ_FAILED ->
            R.string.backup_error_read

        BackupError.FILE_TOO_LARGE ->
            R.string.backup_error_size

        BackupError.EMPTY_FILE ->
            R.string.backup_error_empty

        BackupError.INVALID_BACKUP ->
            R.string.backup_error_invalid

        BackupError.RESTORE_FAILED ->
            R.string.backup_error_restore
    }
