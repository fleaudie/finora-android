package com.fleaudie.finora.feature.settings

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.usecase.ObserveSettingsUseCase
import com.fleaudie.finora.domain.usecase.ResetSettingsUseCase
import com.fleaudie.finora.domain.usecase.UpdateThemeModeUseCase
import com.fleaudie.finora.testing.FakeSettingsRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun createViewModel(repository: FakeSettingsRepository): SettingsViewModel =
        SettingsViewModel(
            observeSettingsUseCase = ObserveSettingsUseCase(repository),
            updateThemeModeUseCase = UpdateThemeModeUseCase(repository),
            resetSettingsUseCase = ResetSettingsUseCase(repository),
        )

    @Test
    fun `loads default settings successfully`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            assertEquals(
                ApplicationSettings(),
                viewModel.uiState.value.settings,
            )
            assertFalse(viewModel.uiState.value.isLoading)
            assertFalse(viewModel.uiState.value.readError)
        }

    @Test
    fun `loads previously selected dark theme`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    ApplicationSettings(ThemeMode.DARK),
                )

            val viewModel = createViewModel(repository)

            runCurrent()

            assertEquals(
                ThemeMode.DARK,
                viewModel.uiState.value.settings.themeMode,
            )
        }

    @Test
    fun `selecting light theme updates settings`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.LIGHT),
            )

            runCurrent()

            assertEquals(
                ThemeMode.LIGHT,
                viewModel.uiState.value.settings.themeMode,
            )
            assertEquals(1, repository.updateCallCount)
            assertFalse(viewModel.uiState.value.isSaving)
        }

    @Test
    fun `selecting dark theme updates settings`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.DARK),
            )

            runCurrent()

            assertEquals(
                ThemeMode.DARK,
                viewModel.uiState.value.settings.themeMode,
            )
            assertEquals(1, repository.updateCallCount)
        }

    @Test
    fun `selecting current theme does not write settings`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.SYSTEM),
            )

            runCurrent()

            assertEquals(0, repository.updateCallCount)
        }

    @Test
    fun `repository changes update ui state reactively`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            repository.emitSettings(
                ApplicationSettings(ThemeMode.DARK),
            )

            runCurrent()

            assertEquals(
                ThemeMode.DARK,
                viewModel.uiState.value.settings.themeMode,
            )
        }

    @Test
    fun `request reset opens confirmation dialog`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(SettingsAction.RequestReset)

            assertTrue(
                viewModel.uiState.value.showResetConfirmation,
            )
            assertEquals(0, repository.resetCallCount)
        }

    @Test
    fun `dismiss reset closes dialog without changing settings`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    ApplicationSettings(ThemeMode.DARK),
                )

            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(SettingsAction.RequestReset)
            viewModel.onAction(SettingsAction.DismissReset)

            assertFalse(
                viewModel.uiState.value.showResetConfirmation,
            )
            assertEquals(0, repository.resetCallCount)
            assertEquals(
                ThemeMode.DARK,
                viewModel.uiState.value.settings.themeMode,
            )
        }

    @Test
    fun `confirm reset restores default settings`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    ApplicationSettings(ThemeMode.DARK),
                )

            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(SettingsAction.RequestReset)
            viewModel.onAction(SettingsAction.ConfirmReset)

            runCurrent()

            assertEquals(
                ApplicationSettings(),
                viewModel.uiState.value.settings,
            )
            assertEquals(1, repository.resetCallCount)
            assertFalse(
                viewModel.uiState.value.showResetConfirmation,
            )
            assertFalse(viewModel.uiState.value.isSaving)
        }

    @Test
    fun `confirm reset without confirmation is ignored`() =
        runTest {
            val repository = FakeSettingsRepository()
            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(SettingsAction.ConfirmReset)

            runCurrent()

            assertEquals(0, repository.resetCallCount)
        }

    @Test
    fun `read failure exposes error state`() =
        runTest {
            val repository = FakeSettingsRepository()
            repository.readException = IOException("Read failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            assertTrue(viewModel.uiState.value.readError)
            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `retry recovers from read failure`() =
        runTest {
            val repository = FakeSettingsRepository()
            repository.readException = IOException("Read failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            repository.readException = null
            repository.emitSettings(
                ApplicationSettings(ThemeMode.DARK),
            )

            viewModel.onAction(SettingsAction.Retry)

            runCurrent()

            assertFalse(viewModel.uiState.value.readError)
            assertFalse(viewModel.uiState.value.isLoading)
            assertEquals(
                ThemeMode.DARK,
                viewModel.uiState.value.settings.themeMode,
            )
            assertEquals(2, repository.observeCallCount)
        }

    @Test
    fun `update failure preserves previous theme`() =
        runTest {
            val repository = FakeSettingsRepository()
            repository.updateException = IOException("Update failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.DARK),
            )

            runCurrent()

            assertEquals(
                SettingsError.UPDATE_THEME_FAILED,
                viewModel.uiState.value.operationError,
            )
            assertEquals(
                ThemeMode.SYSTEM,
                viewModel.uiState.value.settings.themeMode,
            )
            assertFalse(viewModel.uiState.value.isSaving)
        }

    @Test
    fun `reset failure preserves previous settings`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    ApplicationSettings(ThemeMode.DARK),
                )

            repository.resetException = IOException("Reset failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(SettingsAction.RequestReset)
            viewModel.onAction(SettingsAction.ConfirmReset)

            runCurrent()

            assertEquals(
                SettingsError.RESET_SETTINGS_FAILED,
                viewModel.uiState.value.operationError,
            )
            assertEquals(
                ThemeMode.DARK,
                viewModel.uiState.value.settings.themeMode,
            )
            assertFalse(viewModel.uiState.value.isSaving)
        }

    @Test
    fun `dismiss error clears operation error`() =
        runTest {
            val repository = FakeSettingsRepository()
            repository.updateException = IOException("Update failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.DARK),
            )

            runCurrent()

            viewModel.onAction(SettingsAction.DismissError)

            assertNull(viewModel.uiState.value.operationError)
        }

    @Test
    fun `settings cannot be modified during read failure`() =
        runTest {
            val repository = FakeSettingsRepository()
            repository.readException = IOException("Read failed")

            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.DARK),
            )
            viewModel.onAction(SettingsAction.RequestReset)

            runCurrent()

            assertEquals(0, repository.updateCallCount)
            assertFalse(
                viewModel.uiState.value.showResetConfirmation,
            )
        }

    @Test
    fun `saving blocks concurrent preference changes`() =
        runTest {
            val repository = FakeSettingsRepository()
            val updateGate = CompletableDeferred<Unit>()

            repository.beforeUpdate = {
                updateGate.await()
            }

            val viewModel = createViewModel(repository)

            runCurrent()

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.DARK),
            )

            runCurrent()

            assertTrue(viewModel.uiState.value.isSaving)

            viewModel.onAction(
                SettingsAction.SelectTheme(ThemeMode.LIGHT),
            )
            viewModel.onAction(SettingsAction.RequestReset)

            assertEquals(1, repository.updateCallCount)
            assertFalse(
                viewModel.uiState.value.showResetConfirmation,
            )

            updateGate.complete(Unit)

            runCurrent()

            assertFalse(viewModel.uiState.value.isSaving)
            assertEquals(
                ThemeMode.DARK,
                viewModel.uiState.value.settings.themeMode,
            )
        }
}
