package com.fleaudie.finora.domain.testing

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.IOException

internal class FakeSettingsRepository(
    initialSettings: ApplicationSettings = ApplicationSettings(),
) : SettingsRepository {
    private val settings = MutableStateFlow(initialSettings)

    var updateCallCount = 0
        private set

    var resetCallCount = 0
        private set

    var updateException: IOException? = null

    var resetException: IOException? = null

    override fun observeSettings(): Flow<ApplicationSettings> = settings.asStateFlow()

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        updateCallCount++

        updateException?.let { throw it }

        settings.value = settings.value.copy(themeMode = themeMode)
    }

    override suspend fun resetSettings() {
        resetCallCount++

        resetException?.let { throw it }

        settings.value = ApplicationSettings()
    }
}
