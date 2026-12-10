package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<ApplicationSettings> = settingsRepository.observeSettings()
}
