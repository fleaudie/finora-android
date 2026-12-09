package com.fleaudie.finora.feature.dashboard

import com.fleaudie.finora.core.model.DashboardData

sealed interface DashboardUiState {
    data object Loading : DashboardUiState

    data class Empty(
        val data: DashboardData,
    ) : DashboardUiState

    data class Content(
        val data: DashboardData,
    ) : DashboardUiState

    data object Error : DashboardUiState
}
