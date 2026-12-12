package com.fleaudie.finora.feature.backup

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fleaudie.finora.feature.settings.components.BackupSettingsCard
import com.fleaudie.finora.ui.theme.FinoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupSettingsCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun renderCard(
        state: BackupUiState = BackupUiState.Idle,
        enabled: Boolean = true,
        onCreate: () -> Unit = {},
        onRestore: () -> Unit = {},
    ) {
        composeRule.setContent {
            FinoraTheme {
                BackupSettingsCard(
                    state = state,
                    enabled = enabled,
                    onCreateBackup = onCreate,
                    onRestoreBackup = onRestore,
                )
            }
        }
    }

    @Test
    fun displaysBackupTitleAndActions() {
        renderCard()

        composeRule
            .onNodeWithText("Backup & restore")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Create backup")
            .assertIsDisplayed()
            .assertIsEnabled()

        composeRule
            .onNodeWithText("Restore backup")
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun displaysUnencryptedBackupWarning() {
        renderCard()

        composeRule
            .onNodeWithText(
                "New backups are encrypted. Keep your password safe; it cannot be recovered. Older backups may be unencrypted.",
            ).assertIsDisplayed()
    }

    @Test
    fun createButtonInvokesCallback() {
        var calls = 0

        renderCard(onCreate = { calls++ })

        composeRule
            .onNodeWithText("Create backup")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, calls)
        }
    }

    @Test
    fun restoreButtonInvokesCallback() {
        var calls = 0

        renderCard(onRestore = { calls++ })

        composeRule
            .onNodeWithText("Restore backup")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, calls)
        }
    }

    @Test
    fun creatingBackupDisablesBothActions() {
        renderCard(
            state =
                BackupUiState.Loading(
                    BackupOperation.CREATING,
                ),
        )

        assertActionsDisabled()
    }

    @Test
    fun readingBackupDisablesBothActions() {
        renderCard(
            state =
                BackupUiState.Loading(
                    BackupOperation.READING,
                ),
        )

        assertActionsDisabled()
    }

    @Test
    fun restoringBackupDisablesBothActions() {
        renderCard(
            state =
                BackupUiState.Loading(
                    BackupOperation.RESTORING,
                ),
        )

        assertActionsDisabled()
    }

    @Test
    fun externalDisabledStateDisablesBothActions() {
        renderCard(enabled = false)

        assertActionsDisabled()
    }

    @Test
    fun errorStateDisablesBothActions() {
        renderCard(
            state =
                BackupUiState.Error(
                    BackupError.READ_FAILED,
                ),
        )

        assertActionsDisabled()
    }

    private fun assertActionsDisabled() {
        composeRule
            .onNodeWithText("Create backup")
            .assertIsNotEnabled()

        composeRule
            .onNodeWithText("Restore backup")
            .assertIsNotEnabled()
    }
}
