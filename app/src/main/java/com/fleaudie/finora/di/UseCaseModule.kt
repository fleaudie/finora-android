package com.fleaudie.finora.di

import com.fleaudie.finora.domain.usecase.AddMoneyUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    fun provideAddMoneyUseCase(): AddMoneyUseCase {
        return AddMoneyUseCase()
    }
}
