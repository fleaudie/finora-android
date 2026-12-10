package com.fleaudie.finora.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SettingsPersistenceTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun `theme survives datastore recreation`() =
        runTest {
            val file =
                File(
                    temporaryFolder.root,
                    "finora_settings.preferences_pb",
                )

            val dispatcher = StandardTestDispatcher(testScheduler)

            val firstScope =
                CoroutineScope(
                    SupervisorJob() + dispatcher,
                )

            try {
                val firstDataStore =
                    PreferenceDataStoreFactory.create(
                        scope = firstScope,
                        produceFile = { file },
                    )

                val firstRepository =
                    SettingsRepositoryImpl(firstDataStore)

                firstRepository.updateThemeMode(ThemeMode.DARK)

                assertEquals(
                    ThemeMode.DARK,
                    firstRepository.observeSettings().first().themeMode,
                )
            } finally {
                firstScope.coroutineContext[Job]?.cancelAndJoin()
            }

            val secondScope =
                CoroutineScope(
                    SupervisorJob() + dispatcher,
                )

            try {
                val secondDataStore =
                    PreferenceDataStoreFactory.create(
                        scope = secondScope,
                        produceFile = { file },
                    )

                val secondRepository =
                    SettingsRepositoryImpl(secondDataStore)

                assertEquals(
                    ThemeMode.DARK,
                    secondRepository.observeSettings().first().themeMode,
                )
            } finally {
                secondScope.coroutineContext[Job]?.cancelAndJoin()
            }
        }

    @Test
    fun `reset does not modify unrelated storage file`() =
        runTest {
            val unrelatedFile =
                File(
                    temporaryFolder.root,
                    "unrelated_storage.txt",
                )

            val originalContent = "Financial data safety test"

            unrelatedFile.writeText(originalContent)

            val settingsFile =
                File(
                    temporaryFolder.root,
                    "finora_settings.preferences_pb",
                )

            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = { settingsFile },
                )

            val repository = SettingsRepositoryImpl(dataStore)

            repository.updateThemeMode(ThemeMode.DARK)
            repository.resetSettings()

            assertEquals(
                ApplicationSettings(),
                repository.observeSettings().first(),
            )
            assertTrue(unrelatedFile.exists())
            assertEquals(
                originalContent,
                unrelatedFile.readText(),
            )
        }
}
