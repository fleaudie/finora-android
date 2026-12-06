package com.fleaudie.finora.data.di

import android.content.Context
import androidx.room.Room
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.dao.AccountDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideFinoraDatabase(
        @ApplicationContext context: Context,
    ): FinoraDatabase =
        Room
            .databaseBuilder(
                context,
                FinoraDatabase::class.java,
                "finora.db",
            ).build()

    @Provides
    fun provideAccountDao(database: FinoraDatabase): AccountDao = database.accountDao()
}
