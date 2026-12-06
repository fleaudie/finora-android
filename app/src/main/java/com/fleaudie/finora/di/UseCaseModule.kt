package com.fleaudie.finora.di

import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.usecase.SaveAccountUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    fun provideSaveAccountUseCase(repository: AccountRepository): SaveAccountUseCase = SaveAccountUseCase(repository)
}
