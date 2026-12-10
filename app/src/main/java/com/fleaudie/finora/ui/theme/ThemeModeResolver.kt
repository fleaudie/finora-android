package com.fleaudie.finora.ui.theme

import com.fleaudie.finora.core.model.ThemeMode

internal fun resolveDarkTheme(
    themeMode: ThemeMode,
    isSystemDark: Boolean,
): Boolean =
    when (themeMode) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
