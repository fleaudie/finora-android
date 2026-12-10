package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.domain.repository.SettingsRepository

class ResetSettingsUseCase(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() {
        settingsRepository.resetSettings()
    }
}
