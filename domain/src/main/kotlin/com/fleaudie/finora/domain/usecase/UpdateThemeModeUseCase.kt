package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.repository.SettingsRepository

class UpdateThemeModeUseCase(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(themeMode: ThemeMode) {
        settingsRepository.updateThemeMode(themeMode)
    }
}
