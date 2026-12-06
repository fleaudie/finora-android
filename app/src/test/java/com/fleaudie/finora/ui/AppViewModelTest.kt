package com.fleaudie.finora.ui

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.domain.usecase.InitializeCategoriesUseCase
import com.fleaudie.finora.testing.FakeCategoryRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeCategoryRepository()

    private lateinit var viewModel: AppViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun `initial state is loading`() =
        runTest {
            createViewModel()

            assertEquals(
                AppUiState.Loading,
                viewModel.uiState.value,
            )
        }

    @Test
    fun `successful initialization transitions to ready`() =
        runTest {
            createViewModel()
            advanceUntilIdle()

            assertEquals(
                AppUiState.Ready,
                viewModel.uiState.value,
            )
            assertEquals(1, repository.initializationCount)
        }

    @Test
    fun `failed initialization transitions to error`() =
        runTest {
            repository.shouldFailInitialization = true

            createViewModel()
            advanceUntilIdle()

            assertEquals(
                AppUiState.Error,
                viewModel.uiState.value,
            )
        }

    @Test
    fun `retry succeeds after initialization failure`() =
        runTest {
            repository.shouldFailInitialization = true

            createViewModel()
            advanceUntilIdle()

            repository.shouldFailInitialization = false

            viewModel.retry()
            advanceUntilIdle()

            assertEquals(
                AppUiState.Ready,
                viewModel.uiState.value,
            )
            assertEquals(2, repository.initializationCount)
        }

    @Test
    fun `retry is ignored when application is ready`() =
        runTest {
            createViewModel()
            advanceUntilIdle()

            viewModel.retry()
            advanceUntilIdle()

            assertEquals(1, repository.initializationCount)
        }

    private fun createViewModel() {
        viewModel =
            AppViewModel(
                initializeCategoriesUseCase =
                    InitializeCategoriesUseCase(repository),
            )
    }
}
