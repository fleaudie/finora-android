package com.fleaudie.finora.feature.backup

import com.fleaudie.finora.core.model.BackupSummary
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BackupRestoreViewModelTest {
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
    fun selectingFileEntersReadingState() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()

            assertEquals(
                BackupUiState.Loading(BackupOperation.READING),
                harness.viewModel.uiState.value,
            )

            runCurrent()
        }

    @Test
    fun validFileDisplaysCorrectPreview() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()
            runCurrent()

            assertEquals(
                BackupUiState.RestorePreview(
                    BackupSummary.from(harness.codec.decodedBackup),
                ),
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun previewDoesNotModifyFinancialData() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            val originalSnapshot = harness.repository.snapshot

            harness.selectRestoreFile()
            runCurrent()

            assertEquals(0, harness.repository.restoreCalls)
            assertEquals(
                originalSnapshot,
                harness.repository.snapshot,
            )
        }

    @Test
    fun confirmingWithoutPreviewDoesNothing() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.viewModel.onAction(
                BackupAction.ConfirmRestore,
            )

            runCurrent()

            assertEquals(0, harness.repository.restoreCalls)
            assertEquals(
                BackupUiState.Idle,
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun cancellingPreviewPreservesExistingData() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            val originalSnapshot = harness.repository.snapshot

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.CancelRestore,
            )

            assertEquals(0, harness.repository.restoreCalls)
            assertEquals(
                originalSnapshot,
                harness.repository.snapshot,
            )

            assertEquals(
                BackupUiState.Idle,
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun cancelledPreviewCannotBeRestored() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.CancelRestore,
            )

            harness.viewModel.onAction(
                BackupAction.ConfirmRestore,
            )

            runCurrent()

            assertEquals(0, harness.repository.restoreCalls)
        }

    @Test
    fun confirmationEntersRestoringState() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.ConfirmRestore,
            )

            assertEquals(
                BackupUiState.Loading(BackupOperation.RESTORING),
                harness.viewModel.uiState.value,
            )

            runCurrent()
        }

    @Test
    fun confirmedRestoreReplacesFinancialData() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.ConfirmRestore,
            )

            runCurrent()

            assertEquals(
                harness.codec.decodedBackup.data,
                harness.repository.snapshot,
            )

            assertEquals(
                BackupUiState.BackupRestored,
                harness.viewModel.uiState.value,
            )
        }

    @Test
    fun duplicateConfirmationsRestoreOnlyOnce() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()
            runCurrent()

            repeat(2) {
                harness.viewModel.onAction(
                    BackupAction.ConfirmRestore,
                )
            }

            runCurrent()

            assertEquals(1, harness.repository.restoreCalls)
        }

    @Test
    fun confirmationDoesNotReadFileAgain() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.ConfirmRestore,
            )

            runCurrent()

            assertEquals(1, harness.fileHandler.readCalls)
        }

    @Test
    fun dismissingRestoreSuccessReturnsToIdle() =
        runTest {
            harness =
                BackupViewModelTestHarness(
                    StandardTestDispatcher(testScheduler),
                )

            harness.selectRestoreFile()
            runCurrent()

            harness.viewModel.onAction(
                BackupAction.ConfirmRestore,
            )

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
