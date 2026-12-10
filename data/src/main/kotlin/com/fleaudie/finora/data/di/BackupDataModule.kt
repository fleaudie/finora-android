package com.fleaudie.finora.data.di

import com.fleaudie.finora.data.backup.JsonBackupCodec
import com.fleaudie.finora.data.repository.BackupRepositoryImpl
import com.fleaudie.finora.domain.repository.BackupCodec
import com.fleaudie.finora.domain.repository.BackupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class BackupDataModule {
    @Binds
    @Singleton
    abstract fun bindBackupRepository(implementation: BackupRepositoryImpl): BackupRepository

    @Binds
    @Singleton
    abstract fun bindBackupCodec(implementation: JsonBackupCodec): BackupCodec
}
