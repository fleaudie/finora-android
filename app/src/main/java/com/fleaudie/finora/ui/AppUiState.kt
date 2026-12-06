package com.fleaudie.finora.ui

sealed interface AppUiState {
    data object Loading : AppUiState

    data object Ready : AppUiState

    data object Error : AppUiState
}
