package com.fleaudie.finora.testing

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.io.IOException

internal class FakeSettingsRepository(
    initialSettings: ApplicationSettings = ApplicationSettings(),
) : SettingsRepository {
    private val settings = MutableStateFlow(initialSettings)

    var observeCallCount = 0
        private set

    var updateCallCount = 0
        private set

    var resetCallCount = 0
        private set

    var readException: IOException? = null

    var updateException: IOException? = null

    var resetException: IOException? = null

    var beforeUpdate: suspend () -> Unit = {}

    override fun observeSettings(): Flow<ApplicationSettings> =
        flow {
            observeCallCount++

            readException?.let { throw it }

            emitAll(settings)
        }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        updateCallCount++

        beforeUpdate()

        updateException?.let { throw it }

        settings.value = ApplicationSettings(themeMode)
    }

    override suspend fun resetSettings() {
        resetCallCount++

        resetException?.let { throw it }

        settings.value = ApplicationSettings()
    }

    fun emitSettings(applicationSettings: ApplicationSettings) {
        settings.value = applicationSettings
    }
}
