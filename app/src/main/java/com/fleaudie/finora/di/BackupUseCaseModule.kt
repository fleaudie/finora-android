package com.fleaudie.finora.di

import com.fleaudie.finora.domain.repository.BackupCodec
import com.fleaudie.finora.domain.repository.BackupRepository
import com.fleaudie.finora.domain.usecase.CreateBackupUseCase
import com.fleaudie.finora.domain.usecase.PreviewBackupUseCase
import com.fleaudie.finora.domain.usecase.RestoreBackupUseCase
import com.fleaudie.finora.domain.usecase.ValidateBackupUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object BackupUseCaseModule {
    @Provides
    fun provideValidateBackupUseCase(): ValidateBackupUseCase = ValidateBackupUseCase()

    @Provides
    fun provideCreateBackupUseCase(
        repository: BackupRepository,
        codec: BackupCodec,
        validateBackup: ValidateBackupUseCase,
    ): CreateBackupUseCase =
        CreateBackupUseCase(
            repository = repository,
            codec = codec,
            validateBackup = validateBackup,
        )

    @Provides
    fun providePreviewBackupUseCase(
        codec: BackupCodec,
        validateBackup: ValidateBackupUseCase,
    ): PreviewBackupUseCase =
        PreviewBackupUseCase(
            codec = codec,
            validateBackup = validateBackup,
        )

    @Provides
    fun provideRestoreBackupUseCase(
        repository: BackupRepository,
        validateBackup: ValidateBackupUseCase,
    ): RestoreBackupUseCase =
        RestoreBackupUseCase(
            repository = repository,
            validateBackup = validateBackup,
        )
}
