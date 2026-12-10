package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.testing.FakeSettingsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveSettingsUseCaseTest {
    @Test
    fun `observes default application settings`() =
        runTest {
            val repository = FakeSettingsRepository()
            val useCase = ObserveSettingsUseCase(repository)

            assertEquals(ApplicationSettings(), useCase().first())
        }

    @Test
    fun `observes previously selected theme`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    initialSettings =
                        ApplicationSettings(
                            themeMode = ThemeMode.DARK,
                        ),
                )
            val useCase = ObserveSettingsUseCase(repository)

            assertEquals(ThemeMode.DARK, useCase().first().themeMode)
        }

    @Test
    fun `observes theme changes reactively`() =
        runTest {
            val repository = FakeSettingsRepository()
            val useCase = ObserveSettingsUseCase(repository)
            val emissions = mutableListOf<ApplicationSettings>()

            val collectionJob =
                launch(UnconfinedTestDispatcher(testScheduler)) {
                    useCase().take(3).toList(emissions)
                }

            repository.updateThemeMode(ThemeMode.LIGHT)
            repository.updateThemeMode(ThemeMode.DARK)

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
}
