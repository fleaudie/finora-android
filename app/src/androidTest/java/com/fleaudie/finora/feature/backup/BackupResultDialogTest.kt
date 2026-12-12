package com.fleaudie.finora.feature.backup

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fleaudie.finora.feature.backup.components.BackupDialogs
import com.fleaudie.finora.ui.theme.FinoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupResultDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun renderDialog(
        state: BackupUiState,
        onAction: (BackupAction) -> Unit = {},
    ) {
        composeRule.setContent {
            FinoraTheme {
                BackupDialogs(
                    state = state,
                    onAction = onAction,
                )
            }
        }
    }

    @Test
    fun displaysBackupCreatedResult() {
        renderDialog(BackupUiState.BackupCreated)

        composeRule
            .onNodeWithText("Backup created")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText(
                "Your financial backup has been saved successfully.",
            ).assertIsDisplayed()
    }

    @Test
    fun displaysBackupRestoredResult() {
        renderDialog(BackupUiState.BackupRestored)

        composeRule
            .onNodeWithText("Backup restored")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText(
                "Your financial data has been restored successfully.",
            ).assertIsDisplayed()
    }

    @Test
    fun displaysInvalidBackupError() {
        renderDialog(
            BackupUiState.Error(
                BackupError.INVALID_BACKUP,
            ),
        )

        composeRule
            .onNodeWithText("Backup operation failed")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText(
                "Incorrect password or invalid, damaged or unsupported backup.",
            ).assertIsDisplayed()
    }

    @Test
    fun displaysOversizedFileError() {
        renderDialog(
            BackupUiState.Error(
                BackupError.FILE_TOO_LARGE,
            ),
        )

        composeRule
            .onNodeWithText(
                "The backup exceeds the maximum supported file size of 20 MiB.",
            ).assertIsDisplayed()
    }

    @Test
    fun displaysEmptyFileError() {
        renderDialog(
            BackupUiState.Error(
                BackupError.EMPTY_FILE,
            ),
        )

        composeRule
            .onNodeWithText(
                "The selected backup file is empty.",
            ).assertIsDisplayed()
    }

    @Test
    fun dismissButtonDispatchesDismissResult() {
        val actions = mutableListOf<BackupAction>()

        renderDialog(
            state = BackupUiState.BackupCreated,
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText("OK")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(BackupAction.DismissResult),
                actions,
            )
        }
    }

    @Test
    fun idleStateDoesNotDisplayResultDialog() {
        renderDialog(BackupUiState.Idle)

        composeRule
            .onNodeWithText("OK")
            .assertDoesNotExist()
    }
}
