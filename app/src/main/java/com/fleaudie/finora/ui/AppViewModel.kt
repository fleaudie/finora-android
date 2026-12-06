package com.fleaudie.finora.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.domain.usecase.InitializeCategoriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppViewModel
    @Inject
    constructor(
        private val initializeCategoriesUseCase: InitializeCategoriesUseCase,
    ) : ViewModel() {
        private val _uiState =
            MutableStateFlow<AppUiState>(AppUiState.Loading)

        val uiState = _uiState.asStateFlow()

        init {
            initialize()
        }

        fun retry() {
            if (_uiState.value == AppUiState.Error) {
                initialize()
            }
        }

        private fun initialize() {
            _uiState.value = AppUiState.Loading

            viewModelScope.launch {
                try {
                    initializeCategoriesUseCase()
                    _uiState.value = AppUiState.Ready
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    _uiState.value = AppUiState.Error
                }
            }
        }
    }
