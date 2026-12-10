package com.fleaudie.finora.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fleaudie.finora.MainActivity
import com.fleaudie.finora.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun settingsDestinationIsAccessibleFromBottomNavigation() {
        val settingsLabel =
            composeRule.activity.getString(R.string.nav_settings)

        composeRule
            .onNode(
                hasText(settingsLabel) and hasClickAction(),
            ).performClick()

        composeRule
            .onNodeWithText(
                composeRule.activity.getString(R.string.settings_appearance),
            ).assertIsDisplayed()

        composeRule
            .onNode(
                hasText(settingsLabel) and hasClickAction(),
            ).assertIsSelected()
    }

    @Test
    fun canNavigateFromSettingsToDashboardAndBack() {
        val settingsLabel =
            composeRule.activity.getString(R.string.nav_settings)

        val homeLabel =
            composeRule.activity.getString(R.string.nav_home)

        composeRule
            .onNode(
                hasText(settingsLabel) and hasClickAction(),
            ).performClick()

        composeRule
            .onNode(
                hasText(homeLabel) and hasClickAction(),
            ).performClick()

        composeRule
            .onNode(
                hasText(homeLabel) and hasClickAction(),
            ).assertIsSelected()

        composeRule
            .onNode(
                hasText(settingsLabel) and hasClickAction(),
            ).performClick()

        composeRule
            .onNodeWithText(
                composeRule.activity.getString(R.string.settings_appearance),
            ).assertIsDisplayed()
    }
}
