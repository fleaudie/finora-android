package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.testing.FakeSettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.io.IOException

class ResetSettingsUseCaseTest {
    @Test
    fun `restores default application settings`() =
        runTest {
            val repository =
                FakeSettingsRepository(
                    initialSettings = ApplicationSettings(ThemeMode.DARK),
                )
            val useCase = ResetSettingsUseCase(repository)

            useCase()

            assertEquals(
                ApplicationSettings(),
                repository.observeSettings().first(),
            )
            assertEquals(1, repository.resetCallCount)
        }

    @Test
    fun `resetting default settings preserves default values`() =
        runTest {
            val repository = FakeSettingsRepository()
            val useCase = ResetSettingsUseCase(repository)

            useCase()
            useCase()

            assertEquals(
                ApplicationSettings(),
                repository.observeSettings().first(),
            )
            assertEquals(2, repository.resetCallCount)
        }

    @Test
    fun `propagates repository reset failure`() =
        runTest {
            val initialSettings = ApplicationSettings(ThemeMode.DARK)
            val repository =
                FakeSettingsRepository(
                    initialSettings = initialSettings,
                )

            val expectedException = IOException("Unable to reset settings")
            repository.resetException = expectedException

            val useCase = ResetSettingsUseCase(repository)

            val result =
                runCatching {
                    useCase()
                }

            assertSame(expectedException, result.exceptionOrNull())
            assertEquals(
                initialSettings,
                repository.observeSettings().first(),
            )
        }
}
