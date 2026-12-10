package com.fleaudie.finora.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.core.model.ApplicationSettings
import com.fleaudie.finora.core.model.ThemeMode
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SettingsFinancialDataSafetyTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private lateinit var database: FinoraDatabase

    private val account =
        AccountEntity(
            id = "settings-safety-account",
            name = "Settings Safety Account",
            type = "BANK_ACCOUNT",
            openingBalanceMinorUnits = 1_000_000L,
            currencyCode = "TRY",
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    @Before
    fun setUp() {
        val context =
            InstrumentationRegistry
                .getInstrumentation()
                .targetContext

        database =
            Room
                .inMemoryDatabaseBuilder(
                    context,
                    FinoraDatabase::class.java,
                ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun changingThemePreservesFinancialAccount() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = {
                        File(
                            temporaryFolder.root,
                            "theme_safety.preferences_pb",
                        )
                    },
                )

            val repository = SettingsRepositoryImpl(dataStore)
            val accountDao = database.accountDao()

            accountDao.upsertAccount(account)

            repository.updateThemeMode(ThemeMode.LIGHT)
            repository.updateThemeMode(ThemeMode.DARK)

            assertEquals(
                ThemeMode.DARK,
                repository.observeSettings().first().themeMode,
            )

            assertEquals(
                account,
                accountDao.getAccount(account.id),
            )

            assertEquals(
                listOf(account),
                accountDao.observeAccounts().first(),
            )
        }

    @Test
    fun resettingSettingsPreservesFinancialAccounts() =
        runTest {
            val dataStore =
                PreferenceDataStoreFactory.create(
                    scope = backgroundScope,
                    produceFile = {
                        File(
                            temporaryFolder.root,
                            "reset_safety.preferences_pb",
                        )
                    },
                )

            val repository = SettingsRepositoryImpl(dataStore)
            val accountDao = database.accountDao()

            val secondAccount =
                account.copy(
                    id = "settings-safety-account-2",
                    name = "Archived Safety Account",
                    isArchived = true,
                )

            accountDao.upsertAccount(account)
            accountDao.upsertAccount(secondAccount)

            val accountsBeforeReset =
                accountDao.observeAccounts().first()

            repository.updateThemeMode(ThemeMode.DARK)
            repository.resetSettings()

            assertEquals(
                ApplicationSettings(),
                repository.observeSettings().first(),
            )

            assertEquals(
                accountsBeforeReset,
                accountDao.observeAccounts().first(),
            )

            assertEquals(
                account,
                accountDao.getAccount(account.id),
            )

            assertEquals(
                secondAccount,
                accountDao.getAccount(secondAccount.id),
            )
        }
}
