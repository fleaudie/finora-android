package com.fleaudie.finora.feature.settings.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fleaudie.finora.ui.theme.FinoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ResetSettingsDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun displaysFinancialDataSafetyMessage() {
        composeRule.setContent {
            FinoraTheme {
                ResetSettingsDialog(
                    onConfirm = {},
                    onDismiss = {},
                )
            }
        }

        composeRule
            .onNodeWithText("Reset preferences?")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText(
                "Your financial data will not be deleted.",
                substring = true,
            ).assertIsDisplayed()

        composeRule
            .onNodeWithText("Cancel")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Reset")
            .assertIsDisplayed()
    }

    @Test
    fun confirmInvokesOnlyConfirmCallback() {
        var confirmCount = 0
        var dismissCount = 0

        composeRule.setContent {
            FinoraTheme {
                ResetSettingsDialog(
                    onConfirm = { confirmCount++ },
                    onDismiss = { dismissCount++ },
                )
            }
        }

        composeRule
            .onNodeWithText("Reset")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, confirmCount)
            assertEquals(0, dismissCount)
        }
    }

    @Test
    fun cancelInvokesOnlyDismissCallback() {
        var confirmCount = 0
        var dismissCount = 0

        composeRule.setContent {
            FinoraTheme {
                ResetSettingsDialog(
                    onConfirm = { confirmCount++ },
                    onDismiss = { dismissCount++ },
                )
            }
        }

        composeRule
            .onNodeWithText("Cancel")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(0, confirmCount)
            assertEquals(1, dismissCount)
        }
    }
}
