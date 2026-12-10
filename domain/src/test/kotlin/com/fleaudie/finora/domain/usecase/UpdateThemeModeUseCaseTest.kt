package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.testing.FakeSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.io.IOException

class UpdateThemeModeUseCaseTest {
    @Test
    fun `updates theme to light`() =
        runTest {
            val repository = FakeSettingsRepository()
            val useCase = UpdateThemeModeUseCase(repository)

            useCase(ThemeMode.LIGHT)

            assertEquals(
                ThemeMode.LIGHT,
                repository.observeSettings().first().themeMode,
            )
            assertEquals(1, repository.updateCallCount)
        }

    @Test
    fun `updates theme to dark`() =
        runTest {
            val repository = FakeSettingsRepository()
            val useCase = UpdateThemeModeUseCase(repository)

            useCase(ThemeMode.DARK)

            assertEquals(
                ThemeMode.DARK,
                repository.observeSettings().first().themeMode,
            )
            assertEquals(1, repository.updateCallCount)
        }

    @Test
    fun `propagates repository update failure`() =
        runTest {
            val repository = FakeSettingsRepository()
            val expectedException = IOException("Unable to update theme")
            repository.updateException = expectedException

            val useCase = UpdateThemeModeUseCase(repository)

            val result =
                runCatching {
                    useCase(ThemeMode.DARK)
                }

            assertSame(expectedException, result.exceptionOrNull())
            assertEquals(
                ThemeMode.SYSTEM,
                repository.observeSettings().first().themeMode,
            )
        }
}
