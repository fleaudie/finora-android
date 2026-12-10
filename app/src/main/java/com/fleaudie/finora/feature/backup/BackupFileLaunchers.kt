package com.fleaudie.finora.feature.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import com.fleaudie.finora.feature.backup.file.BackupFileName

internal data class BackupFileLaunchers(
    val createBackup: () -> Unit,
    val restoreBackup: () -> Unit,
)

@Composable
internal fun rememberBackupFileLaunchers(onAction: (BackupAction) -> Unit): BackupFileLaunchers {
    val createLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.CreateDocument(
                    BackupFileName.MIME_TYPE,
                ),
        ) { uri ->
            uri?.let {
                onAction(
                    BackupAction.CreateBackup(it.toString()),
                )
            }
        }

    val restoreLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            uri?.let {
                onAction(
                    BackupAction.SelectRestoreFile(it.toString()),
                )
            }
        }

    return BackupFileLaunchers(
        createBackup = {
            createLauncher.launch(
                BackupFileName.create(System.currentTimeMillis()),
            )
        },
        restoreBackup = {
            restoreLauncher.launch(arrayOf("*/*"))
        },
    )
}
