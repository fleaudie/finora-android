package com.fleaudie.finora.feature.backup

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fleaudie.finora.core.model.BackupSummary
import com.fleaudie.finora.feature.backup.components.BackupDialogs
import com.fleaudie.finora.ui.theme.FinoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BackupRestoreDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val summary =
        BackupSummary(
            createdAt = 1_797_000_000_000L,
            accountCount = 3,
            categoryCount = 12,
            transactionCount = 48,
            budgetCount = 4,
        )

    private fun renderDialog(onAction: (BackupAction) -> Unit = {}) {
        composeRule.setContent {
            FinoraTheme {
                BackupDialogs(
                    state = BackupUiState.RestorePreview(summary),
                    onAction = onAction,
                )
            }
        }
    }

    @Test
    fun displaysRestoreConfirmationTitle() {
        renderDialog()

        composeRule
            .onNodeWithText("Restore backup?")
            .assertIsDisplayed()
    }

    @Test
    fun displaysFinancialRecordCounts() {
        renderDialog()

        listOf(
            "Accounts",
            "3",
            "Categories",
            "12",
            "Transactions",
            "48",
            "Budgets",
            "4",
        ).forEach { text ->
            composeRule
                .onNodeWithText(text)
                .performScrollTo()
                .assertIsDisplayed()
        }
    }

    @Test
    fun displaysBackupCreationDate() {
        renderDialog()

        composeRule
            .onNodeWithText(
                "Created:",
                substring = true,
            ).performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun displaysDestructiveRestoreWarning() {
        renderDialog()

        composeRule
            .onNodeWithText(
                "Restoring this backup will replace all existing financial data.",
                substring = true,
            ).performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun displaysPreferencesPreservationMessage() {
        renderDialog()

        composeRule
            .onNodeWithText(
                "Your application preferences will remain unchanged.",
            ).performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun confirmButtonDispatchesConfirmRestore() {
        val actions = mutableListOf<BackupAction>()

        renderDialog(
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText("Restore backup")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(BackupAction.ConfirmRestore),
                actions,
            )
        }
    }

    @Test
    fun cancelButtonDispatchesCancelRestore() {
        val actions = mutableListOf<BackupAction>()

        renderDialog(
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText("Cancel")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(BackupAction.CancelRestore),
                actions,
            )
        }
    }

    @Test
    fun displayingPreviewDoesNotDispatchRestoreAction() {
        val actions = mutableListOf<BackupAction>()

        renderDialog(
            onAction = { actions.add(it) },
        )

        composeRule.runOnIdle {
            assertEquals(
                emptyList<BackupAction>(),
                actions,
            )
        }
    }
}
