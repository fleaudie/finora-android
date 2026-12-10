package com.fleaudie.finora.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.backup.BackupUiState
import com.fleaudie.finora.feature.backup.BackupViewModel
import com.fleaudie.finora.feature.backup.components.BackupDialogs
import com.fleaudie.finora.feature.backup.rememberBackupFileLaunchers
import com.fleaudie.finora.feature.settings.components.AboutSettingsCard
import com.fleaudie.finora.feature.settings.components.BackupSettingsCard
import com.fleaudie.finora.feature.settings.components.ResetSettingsCard
import com.fleaudie.finora.feature.settings.components.ResetSettingsDialog
import com.fleaudie.finora.feature.settings.components.ThemeSettingsCard
import com.fleaudie.finora.ui.components.FinoraScreen

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    backupViewModel: BackupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val backupState by backupViewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val versionName = remember(context) { resolveAppVersion(context) }

    val launchers =
        rememberBackupFileLaunchers(
            onAction = backupViewModel::onAction,
        )

    SettingsContent(
        state = state,
        versionName = versionName,
        onAction = viewModel::onAction,
        modifier = modifier,
        preferencesEnabled = backupState == BackupUiState.Idle,
        backupContent = {
            BackupSettingsCard(
                state = backupState,
                enabled =
                    !state.isSaving &&
                        !state.showResetConfirmation,
                onCreateBackup = launchers.createBackup,
                onRestoreBackup = launchers.restoreBackup,
            )
        },
    )

    if (state.showResetConfirmation) {
        ResetSettingsDialog(
            onConfirm = {
                viewModel.onAction(SettingsAction.ConfirmReset)
            },
            onDismiss = {
                viewModel.onAction(SettingsAction.DismissReset)
            },
        )
    }

    BackupDialogs(
        state = backupState,
        onAction = backupViewModel::onAction,
    )
}

@Composable
internal fun SettingsContent(
    state: SettingsUiState,
    versionName: String,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
    preferencesEnabled: Boolean = true,
    backupContent: @Composable () -> Unit = {},
) {
    FinoraScreen(
        title = stringResource(R.string.settings_title),
        description = stringResource(R.string.settings_description),
        modifier = modifier,
    ) {
        when {
            state.isLoading ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }

            state.readError ->
                SettingsLoadError(
                    onRetry = { onAction(SettingsAction.Retry) },
                )

            else ->
                SettingsPreferencesContent(
                    state = state,
                    versionName = versionName,
                    onAction = onAction,
                    preferencesEnabled = preferencesEnabled,
                    backupContent = backupContent,
                )
        }
    }
}

@Composable
private fun SettingsPreferencesContent(
    state: SettingsUiState,
    versionName: String,
    onAction: (SettingsAction) -> Unit,
    preferencesEnabled: Boolean,
    backupContent: @Composable () -> Unit,
) {
    val enabled =
        preferencesEnabled &&
            !state.isSaving &&
            !state.showResetConfirmation

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (state.isSaving) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
            )
        }

        state.operationError?.let { error ->
            SettingsOperationError(
                error = error,
                onDismiss = {
                    onAction(SettingsAction.DismissError)
                },
            )
        }

        ThemeSettingsCard(
            selectedTheme = state.settings.themeMode,
            enabled = enabled,
            onThemeSelected = { themeMode ->
                onAction(SettingsAction.SelectTheme(themeMode))
            },
        )

        AboutSettingsCard(versionName = versionName)

        backupContent()

        ResetSettingsCard(
            enabled = enabled,
            onReset = {
                onAction(SettingsAction.RequestReset)
            },
        )
    }
}

@Composable
private fun SettingsLoadError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                16.dp,
                Alignment.CenterVertically,
            ),
    ) {
        Text(
            text = stringResource(R.string.settings_load_error),
            color = MaterialTheme.colorScheme.error,
        )

        Button(onClick = onRetry) {
            Text(stringResource(R.string.action_retry))
        }
    }
}

@Composable
private fun SettingsOperationError(
    error: SettingsError,
    onDismiss: () -> Unit,
) {
    val messageRes =
        when (error) {
            SettingsError.UPDATE_THEME_FAILED ->
                R.string.settings_update_theme_error

            SettingsError.RESET_SETTINGS_FAILED ->
                R.string.settings_reset_error
        }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(messageRes),
            color = MaterialTheme.colorScheme.error,
        )

        TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.settings_dismiss))
        }
    }
}
