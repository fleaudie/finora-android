package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.feature.backup.file.BackupFileException
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class BackupErrorViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var harness: BackupViewModelTestHarness

    @After
    fun tearDown() {
        if (::harness.isInitialized) {
            harness.close()
        }
    }

    @Test
    fun readFailureDisplaysReadError() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.fileHandler.readFailure =
                IOException("Read failed")

            harness.selectRestoreFile()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.READ_FAILED),
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun oversizedFileDisplaysSizeError() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.fileHandler.readFailure =
                BackupFileException.FileTooLarge()

            harness.selectRestoreFile()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.FILE_TOO_LARGE),
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun emptyFileDisplaysEmptyError() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.fileHandler.readFailure =
                BackupFileException.EmptyFile()

            harness.selectRestoreFile()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.EMPTY_FILE),
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun invalidJsonDisplaysInvalidBackupError() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.codec.decodeFailure =
                IllegalArgumentException("Invalid JSON")

            harness.selectRestoreFile()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.INVALID_BACKUP),
                harness.viewModel.uiState.value,
            )

            assertEquals(0, harness.repository.restoreCalls)
        }

    @Test
    fun unsupportedVersionPreventsRestore() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.codec.decodedBackup =
                harness.codec.decodedBackup.copy(
                    version = Int.MAX_VALUE,
                )

            harness.selectRestoreFile()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.INVALID_BACKUP),
                harness.viewModel.uiState.value,
            )

            assertEquals(0, harness.repository.restoreCalls)
        }

    @Test
    fun restoreFailureDisplaysRestoreError() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            val originalSnapshot = harness.repository.snapshot

            harness.repository.restoreFailure =
                IllegalStateException("Restore failed")

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.ConfirmRestore,
            )

            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.RESTORE_FAILED),
                harness.viewModel.uiState.value,
            )

            assertEquals(
                originalSnapshot,
                harness.repository.snapshot,
            )
        }

    @Test
    fun dismissingErrorReturnsToIdle() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.fileHandler.readFailure =
                IOException("Read failed")

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.DismissResult,
            )

            assertEquals(
                BackupUiState.Idle,
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun backupCanBeRetriedAfterFailure() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.fileHandler.writeFailure =
                IOException("Write failed")

            harness.createBackup()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.DismissResult,
            )

            harness.fileHandler.writeFailure = null

            harness.createBackup()
            runCurrent()

            assertEquals(
                BackupUiState.BackupCreated,
                harness.viewModel.uiState.value,
            )

            assertEquals(2, harness.fileHandler.writeCalls)
        }
}
