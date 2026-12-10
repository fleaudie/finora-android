package com.fleaudie.finora.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.data.mapper.SettingsPreferenceKeys
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsRepositoryImplTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun settingsFile(): File =
        File(
            temporaryFolder.root,
            "finora_settings.preferences_pb",
        )

    @Test
    fun `observes default settings when no preference exists`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            val repository = SettingsRepositoryImpl(dataStore)

            assertEquals(
                ApplicationSettings(),
                repository.observeSettings().first(),
            )
        }

    @Test
    fun `persists light theme`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            val repository = SettingsRepositoryImpl(dataStore)

            repository.updateThemeMode(ThemeMode.LIGHT)

            assertEquals(
                ThemeMode.LIGHT,
                repository.observeSettings().first().themeMode,
            )
            assertEquals(
                "LIGHT",
                dataStore.data.first()[SettingsPreferenceKeys.THEME_MODE],
            )
        }

    @Test
    fun `persists dark theme`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            val repository = SettingsRepositoryImpl(dataStore)

            repository.updateThemeMode(ThemeMode.DARK)

            assertEquals(
                ThemeMode.DARK,
                repository.observeSettings().first().themeMode,
            )
            assertEquals(
                "DARK",
                dataStore.data.first()[SettingsPreferenceKeys.THEME_MODE],
            )
        }

    @Test
    fun `persists system theme after dark theme`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            val repository = SettingsRepositoryImpl(dataStore)

            repository.updateThemeMode(ThemeMode.DARK)
            repository.updateThemeMode(ThemeMode.SYSTEM)

            assertEquals(
                ThemeMode.SYSTEM,
                repository.observeSettings().first().themeMode,
            )
            assertEquals(
                "SYSTEM",
                dataStore.data.first()[SettingsPreferenceKeys.THEME_MODE],
            )
        }

    @Test
    fun `observes theme updates reactively`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            val repository = SettingsRepositoryImpl(dataStore)
            val emissions = mutableListOf<ApplicationSettings>()

            val collectionJob =
                launch {
                    repository
                        .observeSettings()
                        .take(3)
                        .toList(emissions)
                }

            runCurrent()

            repository.observeSettings().first()
            runCurrent()

            repository.updateThemeMode(ThemeMode.LIGHT)
            runCurrent()

            repository.updateThemeMode(ThemeMode.DARK)
            runCurrent()

            collectionJob.join()

            assertEquals(
                listOf(
                    ApplicationSettings(ThemeMode.SYSTEM),
                    ApplicationSettings(ThemeMode.LIGHT),
                    ApplicationSettings(ThemeMode.DARK),
                ),
                emissions,
            )
        }

    @Test
    fun `reset restores default settings`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            val repository = SettingsRepositoryImpl(dataStore)

            repository.updateThemeMode(ThemeMode.DARK)
            repository.resetSettings()

            assertEquals(
                ApplicationSettings(),
                repository.observeSettings().first(),
            )
            assertEquals(
                emptyMap<Any, Any>(),
                dataStore.data.first().asMap(),
            )
        }

    @Test
    fun `reset is idempotent`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            val repository = SettingsRepositoryImpl(dataStore)

            repository.updateThemeMode(ThemeMode.LIGHT)
            repository.resetSettings()
            repository.resetSettings()

            assertEquals(
                ApplicationSettings(),
                repository.observeSettings().first(),
            )
        }

    @Test
    fun `invalid stored theme returns system theme`() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = ::settingsFile,
                )

            dataStore.edit { preferences ->
                preferences[SettingsPreferenceKeys.THEME_MODE] = "INVALID"
            }

            val repository = SettingsRepositoryImpl(dataStore)

            assertEquals(
                ThemeMode.SYSTEM,
                repository.observeSettings().first().themeMode,
            )
        }
}
