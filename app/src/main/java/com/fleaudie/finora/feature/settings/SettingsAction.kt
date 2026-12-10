package com.fleaudie.finora.feature.settings

import com.fleaudie.finora.core.model.ThemeMode

sealed interface SettingsAction {
    data class SelectTheme(
        val themeMode: ThemeMode,
    ) : SettingsAction

    data object RequestReset : SettingsAction

    data object ConfirmReset : SettingsAction

    data object DismissReset : SettingsAction

    data object Retry : SettingsAction

    data object DismissError : SettingsAction
}
