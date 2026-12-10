package com.fleaudie.finora.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.data.mapper.SettingsPreferenceKeys
import com.fleaudie.finora.data.mapper.toApplicationSettings
import com.fleaudie.finora.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class SettingsRepositoryImpl
    @Inject
    constructor(
        private val dataStore: DataStore<Preferences>,
    ) : SettingsRepository {
        override fun observeSettings(): Flow<ApplicationSettings> =
            dataStore.data
                .map { preferences ->
                    preferences.toApplicationSettings()
                }.distinctUntilChanged()

        override suspend fun updateThemeMode(themeMode: ThemeMode) {
            dataStore.edit { preferences ->
                preferences[SettingsPreferenceKeys.THEME_MODE] = themeMode.name
            }
        }

        override suspend fun resetSettings() {
            dataStore.edit { preferences ->
                preferences.clear()
            }
        }
    }
