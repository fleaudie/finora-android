package com.fleaudie.finora.domain.repository

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun observeSettings(): Flow<ApplicationSettings>

    suspend fun updateThemeMode(themeMode: ThemeMode)

    suspend fun resetSettings()
}
