package com.fleaudie.finora.di

import com.fleaudie.finora.feature.backup.file.BackupFileHandler
import com.fleaudie.finora.feature.backup.file.SafBackupFileHandler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BackupFileModule {
    @Binds
    @Singleton
    abstract fun bindBackupFileHandler(implementation: SafBackupFileHandler): BackupFileHandler
}
