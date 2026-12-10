package com.fleaudie.finora.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.usecase.ObserveSettingsUseCase
import com.fleaudie.finora.domain.usecase.ResetSettingsUseCase
import com.fleaudie.finora.domain.usecase.UpdateThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel
    @Inject
    constructor(
        private val observeSettingsUseCase: ObserveSettingsUseCase,
        private val updateThemeModeUseCase: UpdateThemeModeUseCase,
        private val resetSettingsUseCase: ResetSettingsUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(SettingsUiState())
        val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

        private var observationJob: Job? = null

        init {
            observeSettings()
        }

        fun onAction(action: SettingsAction) {
            when (action) {
                is SettingsAction.SelectTheme -> selectTheme(action.themeMode)
                SettingsAction.RequestReset -> requestReset()
                SettingsAction.ConfirmReset -> confirmReset()
                SettingsAction.DismissReset -> dismissReset()
                SettingsAction.Retry -> retry()
                SettingsAction.DismissError -> dismissError()
            }
        }

        private fun observeSettings() {
            observationJob?.cancel()

            _uiState.update {
                it.copy(
                    isLoading = true,
                    readError = false,
                )
            }

            observationJob =
                viewModelScope.launch {
                    observeSettingsUseCase()
                        .catch { exception ->
                            if (exception !is IOException) {
                                throw exception
                            }

                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    readError = true,
                                )
                            }
                        }.collect { settings ->
                            _uiState.update {
                                it.copy(
                                    settings = settings,
                                    isLoading = false,
                                    readError = false,
                                )
                            }
                        }
                }
        }

        private fun selectTheme(themeMode: ThemeMode) {
            val state = _uiState.value

            if (!canModifySettings() || state.settings.themeMode == themeMode) {
                return
            }

            executeOperation(SettingsError.UPDATE_THEME_FAILED) {
                updateThemeModeUseCase(themeMode)
            }
        }

        private fun requestReset() {
            if (!canModifySettings()) {
                return
            }

            _uiState.update {
                it.copy(showResetConfirmation = true)
            }
        }

        private fun confirmReset() {
            if (!_uiState.value.showResetConfirmation) {
                return
            }

            dismissReset()

            if (!canModifySettings()) {
                return
            }

            executeOperation(SettingsError.RESET_SETTINGS_FAILED) {
                resetSettingsUseCase()
            }
        }

        private fun dismissReset() {
            _uiState.update {
                it.copy(showResetConfirmation = false)
            }
        }

        private fun retry() {
            val state = _uiState.value

            if (state.readError && !state.isSaving) {
                observeSettings()
            }
        }

        private fun dismissError() {
            _uiState.update {
                it.copy(operationError = null)
            }
        }

        private fun canModifySettings(): Boolean {
            val state = _uiState.value

            return !state.isLoading &&
                !state.isSaving &&
                !state.readError &&
                !state.showResetConfirmation
        }

        private fun executeOperation(
            error: SettingsError,
            operation: suspend () -> Unit,
        ) {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    operationError = null,
                )
            }

            viewModelScope.launch {
                try {
                    operation()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: IOException) {
                    _uiState.update {
                        it.copy(operationError = error)
                    }
                } finally {
                    _uiState.update {
                        it.copy(isSaving = false)
                    }
                }
            }
        }
    }
