package com.fleaudie.finora.di

import com.fleaudie.finora.domain.repository.SettingsRepository
import com.fleaudie.finora.domain.usecase.ObserveSettingsUseCase
import com.fleaudie.finora.domain.usecase.ResetSettingsUseCase
import com.fleaudie.finora.domain.usecase.UpdateThemeModeUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object SettingsUseCaseModule {
    @Provides
    fun provideObserveSettingsUseCase(repository: SettingsRepository): ObserveSettingsUseCase =
        ObserveSettingsUseCase(repository)

    @Provides
    fun provideUpdateThemeModeUseCase(repository: SettingsRepository): UpdateThemeModeUseCase =
        UpdateThemeModeUseCase(repository)

    @Provides
    fun provideResetSettingsUseCase(repository: SettingsRepository): ResetSettingsUseCase =
        ResetSettingsUseCase(repository)
}
