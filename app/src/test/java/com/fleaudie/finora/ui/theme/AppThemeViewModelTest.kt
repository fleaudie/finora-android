package com.fleaudie.finora.ui.theme

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.usecase.ObserveSettingsUseCase
import com.fleaudie.finora.testing.FakeSettingsRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AppThemeViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(repository: FakeSettingsRepository): AppThemeViewModel =
        AppThemeViewModel(
            observeSettingsUseCase = ObserveSettingsUseCase(repository),
        )

    @Test
    fun `default theme is system`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            assertEquals(
                ThemeMode.SYSTEM,
                viewModel.themeMode.value,
            )
        }

    @Test
    fun `loads persisted light theme`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    ApplicationSettings(ThemeMode.LIGHT),
                )

            val viewModel = createViewModel(repository)

            runCurrent()

            assertEquals(
                ThemeMode.LIGHT,
                viewModel.themeMode.value,
            )
        }

    @Test
    fun `loads persisted dark theme`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    ApplicationSettings(ThemeMode.DARK),
                )

            val viewModel = createViewModel(repository)

            runCurrent()

            assertEquals(
                ThemeMode.DARK,
                viewModel.themeMode.value,
            )
        }

    @Test
    fun `observes theme changes reactively`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            repository.emitSettings(
                ApplicationSettings(ThemeMode.LIGHT),
            )

            runCurrent()

            assertEquals(
                ThemeMode.LIGHT,
                viewModel.themeMode.value,
            )

            repository.emitSettings(
                ApplicationSettings(ThemeMode.DARK),
            )

            runCurrent()

            assertEquals(
                ThemeMode.DARK,
                viewModel.themeMode.value,
            )
        }

    @Test
    fun `reset restores global system theme`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    ApplicationSettings(ThemeMode.DARK),
                )

            val viewModel = createViewModel(repository)

            runCurrent()

            repository.resetSettings()

            runCurrent()

            assertEquals(
                ThemeMode.SYSTEM,
                viewModel.themeMode.value,
            )
        }

    @Test
    fun `initial read failure preserves system theme`() =
        runTest {
            val repository = FakeSettingsRepository()
            repository.readException = IOException("Read failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            assertEquals(
                ThemeMode.SYSTEM,
                viewModel.themeMode.value,
            )
            assertEquals(1, repository.observeCallCount)

            repository.readException = null

            advanceTimeBy(1_000L)
            runCurrent()
        }

    @Test
    fun `retries reading settings after io failure`() =
        runTest {
            val repository = FakeSettingsRepository()
            repository.readException = IOException("Read failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            repository.readException = null
            repository.emitSettings(
                ApplicationSettings(ThemeMode.DARK),
            )

            advanceTimeBy(1_000L)
            runCurrent()

            assertEquals(
                ThemeMode.DARK,
                viewModel.themeMode.value,
            )
            assertEquals(2, repository.observeCallCount)
        }
}
