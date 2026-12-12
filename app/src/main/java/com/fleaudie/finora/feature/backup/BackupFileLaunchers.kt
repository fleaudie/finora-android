package com.fleaudie.finora.feature.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.fleaudie.finora.feature.backup.components.BackupPasswordDialog
import com.fleaudie.finora.feature.backup.file.BackupFileName

internal data class BackupFileLaunchers(
    val createBackup: () -> Unit,
    val restoreBackup: () -> Unit,
)

@Composable
internal fun rememberBackupFileLaunchers(onAction: (BackupAction) -> Unit): BackupFileLaunchers {
    var pending by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val createLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.CreateDocument(
                    BackupFileName.MIME_TYPE,
                ),
        ) { uri ->
            uri?.let {
                pending = it.toString() to true
            }
        }

    val restoreLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument(),
        ) { uri ->
            uri?.let {
                pending = it.toString() to false
            }
        }

    pending?.let { (uri, creating) ->
        BackupPasswordDialog(
            creating = creating,
            onDismiss = { pending = null },
            onConfirm = { password ->
                pending = null
                onAction(
                    if (creating) {
                        BackupAction.CreateBackup(uri, password)
                    } else {
                        BackupAction.SelectRestoreFile(uri, password)
                    },
                )
            },
        )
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
