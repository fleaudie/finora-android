package com.fleaudie.finora.data.mapper

import androidx.datastore.preferences.core.Preferences
import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode

internal fun Preferences.toApplicationSettings(): ApplicationSettings {
    val storedThemeMode = this[SettingsPreferenceKeys.THEME_MODE]

    val themeMode =
        ThemeMode.entries.firstOrNull { mode ->
            mode.name == storedThemeMode
        } ?: ThemeMode.SYSTEM

    return ApplicationSettings(
        themeMode = themeMode,
    )
}
