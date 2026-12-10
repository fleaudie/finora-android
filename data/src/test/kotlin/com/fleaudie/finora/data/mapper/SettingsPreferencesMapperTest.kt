package com.fleaudie.finora.data.mapper

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.preferencesOf
import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsPreferencesMapperTest {
    @Test
    fun `empty preferences return default settings`() {
        val preferences = emptyPreferences()

        assertEquals(
            ApplicationSettings(),
            preferences.toApplicationSettings(),
        )
    }

    @Test
    fun `maps stored system theme`() {
        val preferences =
            preferencesOf(
                SettingsPreferenceKeys.THEME_MODE to "SYSTEM",
            )

        assertEquals(
            ThemeMode.SYSTEM,
            preferences.toApplicationSettings().themeMode,
        )
    }

    @Test
    fun `maps stored light theme`() {
        val preferences =
            preferencesOf(
                SettingsPreferenceKeys.THEME_MODE to "LIGHT",
            )

        assertEquals(
            ThemeMode.LIGHT,
            preferences.toApplicationSettings().themeMode,
        )
    }

    @Test
    fun `maps stored dark theme`() {
        val preferences =
            preferencesOf(
                SettingsPreferenceKeys.THEME_MODE to "DARK",
            )

        assertEquals(
            ThemeMode.DARK,
            preferences.toApplicationSettings().themeMode,
        )
    }

    @Test
    fun `unknown theme falls back to system`() {
        val preferences =
            preferencesOf(
                SettingsPreferenceKeys.THEME_MODE to "UNKNOWN",
            )

        assertEquals(
            ThemeMode.SYSTEM,
            preferences.toApplicationSettings().themeMode,
        )
    }

    @Test
    fun `empty theme falls back to system`() {
        val preferences =
            preferencesOf(
                SettingsPreferenceKeys.THEME_MODE to "",
            )

        assertEquals(
            ThemeMode.SYSTEM,
            preferences.toApplicationSettings().themeMode,
        )
    }

    @Test
    fun `lowercase theme falls back to system`() {
        val preferences =
            preferencesOf(
                SettingsPreferenceKeys.THEME_MODE to "dark",
            )

        assertEquals(
            ThemeMode.SYSTEM,
            preferences.toApplicationSettings().themeMode,
        )
    }

    @Test
    fun `whitespace theme falls back to system`() {
        val preferences =
            preferencesOf(
                SettingsPreferenceKeys.THEME_MODE to "   ",
            )

        assertEquals(
            ThemeMode.SYSTEM,
            preferences.toApplicationSettings().themeMode,
        )
    }
}
