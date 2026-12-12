package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class BackupCreateViewModelTest {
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
    fun initialStateIsIdle() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            assertEquals(
                BackupUiState.Idle,
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun createBackupEntersLoadingState() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.createBackup()

            assertEquals(
                BackupUiState.Loading(BackupOperation.CREATING),
                harness.viewModel.uiState.value,
            )

            runCurrent()
        }

    @Test
    fun successfulBackupWritesEncodedContent() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.createBackup()
            runCurrent()

            assertEquals(
                "encoded-backup",
                BackupEncryption.decrypt(requireNotNull(harness.fileHandler.writtenContent), "test-password-123"),
            )

            assertEquals(
                BackupUiState.BackupCreated,
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun backupUsesProvidedTimestamp() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.createBackup()
            runCurrent()

            assertEquals(
                BackupViewModelTestFixtures.TIMESTAMP,
                harness.codec.encodedBackup?.createdAt,
            )
        }

    @Test
    fun creatingBackupDoesNotRestoreData() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.createBackup()
            runCurrent()

            assertEquals(0, harness.repository.restoreCalls)
            assertEquals(1, harness.repository.snapshotCalls)
        }

    @Test
    fun duplicateCreateActionsAreIgnored() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.createBackup()
            harness.createBackup()
            runCurrent()

            assertEquals(1, harness.repository.snapshotCalls)
            assertEquals(1, harness.fileHandler.writeCalls)
        }

    @Test
    fun restoreSelectionIsIgnoredWhileCreatingBackup() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.createBackup()
            harness.selectRestoreFile()
            runCurrent()

            assertEquals(0, harness.fileHandler.readCalls)
        }

    @Test
    fun snapshotFailurePreventsFileWriting() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.repository.snapshotFailure =
                IllegalStateException("Snapshot failed")

            harness.createBackup()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.CREATE_FAILED),
                harness.viewModel.uiState.value,
            )

            assertNull(harness.fileHandler.writtenContent)
            assertEquals(0, harness.fileHandler.writeCalls)
        }

    @Test
    fun encodingFailurePreventsFileWriting() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.codec.encodeFailure =
                IllegalArgumentException("Encoding failed")

            harness.createBackup()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.CREATE_FAILED),
                harness.viewModel.uiState.value,
            )

            assertEquals(0, harness.fileHandler.writeCalls)
        }

    @Test
    fun writeFailureDisplaysWriteError() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.fileHandler.writeFailure =
                IOException("Write failed")

            harness.createBackup()
            runCurrent()

            assertEquals(
                BackupUiState.Error(BackupError.WRITE_FAILED),
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun dismissingSuccessReturnsToIdle() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.createBackup()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.DismissResult,
            )

            assertEquals(
                BackupUiState.Idle,
                harness.viewModel.uiState.value,
            )
        }
}
