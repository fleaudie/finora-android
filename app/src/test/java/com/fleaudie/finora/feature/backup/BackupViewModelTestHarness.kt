package com.fleaudie.finora.feature.backup

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.domain.usecase.CreateBackupUseCase
import com.fleaudie.finora.domain.usecase.PreviewBackupUseCase
import com.fleaudie.finora.domain.usecase.RestoreBackupUseCase
import com.fleaudie.finora.domain.usecase.ValidateBackupUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.cancel

internal class BackupViewModelTestHarness(
    dispatcher: CoroutineDispatcher,
) {
    val repository =
        FakeBackupRepository(
            BackupViewModelTestFixtures.emptySnapshot(),
        )

    val codec =
        FakeBackupCodec(
            BackupViewModelTestFixtures.validBackup(),
        )

    val fileHandler = FakeBackupFileHandler()

    private val validator = ValidateBackupUseCase()

    val viewModel =
        BackupViewModel(
            createBackup =
                CreateBackupUseCase(
                    repository,
                    codec,
                    validator,
                ),
            previewBackup =
                PreviewBackupUseCase(
                    codec,
                    validator,
                ),
            restoreBackup =
                RestoreBackupUseCase(
                    repository,
                    validator,
                ),
            fileHandler = fileHandler,
            computationDispatcher = dispatcher,
            currentTimeMillis = {
                BackupViewModelTestFixtures.TIMESTAMP
            },
        )

    fun createBackup() {
        viewModel.onAction(
            BackupAction.CreateBackup(TEST_URI, "test-password-123"),
        )
    }

    fun selectRestoreFile() {
        viewModel.onAction(
            BackupAction.SelectRestoreFile(TEST_URI, ""),
        )
    }

    fun close() {
        viewModel.viewModelScope.cancel()
    }

    private companion object {
        const val TEST_URI = "content://finora-test/backup.json"
    }
}
