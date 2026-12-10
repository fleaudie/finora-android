package com.fleaudie.finora.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.ui.theme.FinoraTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun renderSettings(
        state: SettingsUiState =
            SettingsUiState(isLoading = false),
        onAction: (SettingsAction) -> Unit = {},
    ) {
        composeRule.setContent {
            FinoraTheme {
                SettingsContent(
                    state = state,
                    versionName = "0.1.0-alpha",
                    onAction = onAction,
                )
            }
        }
    }

    @Test
    fun displaysSettingsTitleAndAppearanceOptions() {
        renderSettings()

        composeRule
            .onNodeWithText("Settings")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Appearance")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("System default")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Light")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Dark")
            .assertIsDisplayed()
    }

    @Test
    fun systemThemeIsSelectedByDefault() {
        renderSettings()

        composeRule
            .onNodeWithText("System default")
            .assertIsSelected()
    }

    @Test
    fun displaysPreviouslySelectedDarkTheme() {
        renderSettings(
            state =
                SettingsUiState(
                    settings = ApplicationSettings(ThemeMode.DARK),
                    isLoading = false,
                ),
        )

        composeRule
            .onNodeWithText("Dark")
            .assertIsSelected()
    }

    @Test
    fun selectingLightDispatchesThemeAction() {
        val actions = mutableListOf<SettingsAction>()

        renderSettings(
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText("Light")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(SettingsAction.SelectTheme(ThemeMode.LIGHT)),
                actions,
            )
        }
    }

    @Test
    fun selectingDarkDispatchesThemeAction() {
        val actions = mutableListOf<SettingsAction>()

        renderSettings(
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText("Dark")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(SettingsAction.SelectTheme(ThemeMode.DARK)),
                actions,
            )
        }
    }

    @Test
    fun displaysApplicationVersion() {
        renderSettings()

        composeRule
            .onNodeWithText("About")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Finora")
            .performScrollTo()
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("0.1.0-alpha")
            .performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun resetButtonDispatchesRequestResetAction() {
        val actions = mutableListOf<SettingsAction>()

        renderSettings(
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText("Reset preferences")
            .performScrollTo()
            .performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(SettingsAction.RequestReset),
                actions,
            )
        }
    }

    @Test
    fun savingDisablesPreferenceControls() {
        renderSettings(
            state =
                SettingsUiState(
                    isLoading = false,
                    isSaving = true,
                ),
        )

        composeRule
            .onNodeWithText("Light")
            .assertIsNotEnabled()

        composeRule
            .onNodeWithText("Dark")
            .assertIsNotEnabled()

        composeRule
            .onNodeWithText("Reset preferences")
            .performScrollTo()
            .assertIsNotEnabled()
    }

    @Test
    fun readErrorDisplaysRetryAndDispatchesAction() {
        val actions = mutableListOf<SettingsAction>()
        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        renderSettings(
            state =
                SettingsUiState(
                    isLoading = false,
                    readError = true,
                ),
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText(
                context.getString(R.string.settings_load_error),
            ).assertIsDisplayed()

        composeRule
            .onNodeWithText(
                context.getString(R.string.action_retry),
            ).assertIsDisplayed()
            .performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(SettingsAction.Retry),
                actions,
            )
        }
    }

    @Test
    fun loadingHidesPreferenceControls() {
        renderSettings(
            state = SettingsUiState(isLoading = true),
        )

        composeRule
            .onNodeWithText("Light")
            .assertDoesNotExist()

        composeRule
            .onNodeWithText("Dark")
            .assertDoesNotExist()

        composeRule
            .onNodeWithText("Reset preferences")
            .assertDoesNotExist()
    }

    @Test
    fun updateErrorDisplaysMessageAndDispatchesDismissAction() {
        val actions = mutableListOf<SettingsAction>()
        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        renderSettings(
            state =
                SettingsUiState(
                    isLoading = false,
                    operationError = SettingsError.UPDATE_THEME_FAILED,
                ),
            onAction = { actions.add(it) },
        )

        composeRule
            .onNodeWithText(
                context.getString(R.string.settings_update_theme_error),
            ).assertIsDisplayed()

        composeRule
            .onNodeWithText(
                context.getString(R.string.settings_dismiss),
            ).performClick()

        composeRule.runOnIdle {
            assertEquals(
                listOf(SettingsAction.DismissError),
                actions,
            )
        }
    }

    @Test
    fun resetErrorDisplaysMessageWithoutDisablingControls() {
        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        renderSettings(
            state =
                SettingsUiState(
                    isLoading = false,
                    operationError = SettingsError.RESET_SETTINGS_FAILED,
                ),
        )

        composeRule
            .onNodeWithText(
                context.getString(R.string.settings_reset_error),
            ).assertIsDisplayed()

        composeRule
            .onNodeWithText("Light")
            .assertIsEnabled()

        composeRule
            .onNodeWithText("Reset preferences")
            .performScrollTo()
            .assertIsEnabled()
    }

    @Test
    fun onlyLightThemeIsSelectedWhenLightIsActive() {
        renderSettings(
            state =
                SettingsUiState(
                    settings = ApplicationSettings(ThemeMode.LIGHT),
                    isLoading = false,
                ),
        )

        composeRule
            .onNodeWithText("Light")
            .assertIsSelected()

        composeRule
            .onNodeWithText("Dark")
            .assertIsNotSelected()

        composeRule
            .onNodeWithText("System default")
            .assertIsNotSelected()
    }
}
