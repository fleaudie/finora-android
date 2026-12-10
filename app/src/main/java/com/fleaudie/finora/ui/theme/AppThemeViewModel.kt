package com.fleaudie.finora.ui.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.domain.usecase.ObserveSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import java.io.IOException
import javax.inject.Inject

private const val THEME_RETRY_DELAY_MILLIS = 1_000L

@HiltViewModel
class AppThemeViewModel
    @Inject
    constructor(
        observeSettingsUseCase: ObserveSettingsUseCase,
    ) : ViewModel() {
        val themeMode: StateFlow<ThemeMode> =
            observeSettingsUseCase()
                .map { settings ->
                    settings.themeMode
                }.retryWhen { cause, _ ->
                    if (cause is IOException) {
                        delay(THEME_RETRY_DELAY_MILLIS)
                        true
                    } else {
                        false
                    }
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.Eagerly,
                    initialValue = ThemeMode.SYSTEM,
                )
    }
