package com.fleaudie.finora.feature.settings

import com.fleaudie.finora.core.model.ApplicationSettings

data class SettingsUiState(
    val settings: ApplicationSettings = ApplicationSettings(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val showResetConfirmation: Boolean = false,
    val readError: Boolean = false,
    val operationError: SettingsError? = null,
)
