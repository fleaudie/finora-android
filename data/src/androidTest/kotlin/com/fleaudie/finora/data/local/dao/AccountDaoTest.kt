package com.fleaudie.finora.data.local.dao

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AccountDaoTest {
    private lateinit var database: FinoraDatabase
    private lateinit var accountDao: AccountDao

    private val account =
        AccountEntity(
            id = "account-1",
            name = "Main Account",
            type = "BANK_ACCOUNT",
            openingBalanceMinorUnits = 100_000L,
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

        accountDao = database.accountDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAccountAndRetrieveById() =
        runTest {
            accountDao.upsertAccount(account)

            val result = accountDao.getAccount(account.id)

            assertEquals(account, result)
        }

    @Test
    fun updateAccountWithoutCreatingDuplicate() =
        runTest {
            accountDao.upsertAccount(account)

            val updatedAccount =
                account.copy(
                    name = "Updated Account",
                    openingBalanceMinorUnits = 250_000L,
                    updatedAt = 2000L,
                )

            accountDao.upsertAccount(updatedAccount)

            val accounts = accountDao.observeAccounts().first()

            assertEquals(1, accounts.size)
            assertEquals(updatedAccount, accounts.single())
        }

    @Test
    fun observeAccountById() =
        runTest {
            accountDao.upsertAccount(account)

            val result =
                accountDao.observeAccount(account.id).first()

            assertEquals(account, result)
        }

    @Test
    fun returnNullForMissingAccount() =
        runTest {
            assertNull(accountDao.getAccount("missing-account"))

            assertNull(
                accountDao.observeAccount("missing-account").first(),
            )
        }

    @Test
    fun archiveAccountPreservesData() =
        runTest {
            accountDao.upsertAccount(account)

            accountDao.updateArchiveStatus(
                id = account.id,
                isArchived = true,
                updatedAt = 2000L,
            )

            val result =
                requireNotNull(accountDao.getAccount(account.id))

            assertTrue(result.isArchived)
            assertEquals(2000L, result.updatedAt)
            assertEquals(account.id, result.id)
            assertEquals(account.name, result.name)
            assertEquals(
                account.openingBalanceMinorUnits,
                result.openingBalanceMinorUnits,
            )
        }

    @Test
    fun restoreArchivedAccount() =
        runTest {
            accountDao.upsertAccount(
                account.copy(isArchived = true),
            )

            accountDao.updateArchiveStatus(
                id = account.id,
                isArchived = false,
                updatedAt = 3000L,
            )

            val result =
                requireNotNull(accountDao.getAccount(account.id))

            assertFalse(result.isArchived)
            assertEquals(3000L, result.updatedAt)
        }

    @Test
    fun activeAccountsAreListedBeforeArchivedAccounts() =
        runTest {
            val archivedAccount =
                account.copy(
                    id = "account-2",
                    isArchived = true,
                    createdAt = 3000L,
                )

            accountDao.upsertAccount(archivedAccount)
            accountDao.upsertAccount(account)

            val accounts = accountDao.observeAccounts().first()

            assertEquals(
                listOf(account, archivedAccount),
                accounts,
            )
        }

    @Test
    fun accountsAreOrderedByCreationDate() =
        runTest {
            val newerAccount =
                account.copy(
                    id = "account-2",
                    createdAt = 2000L,
                    updatedAt = 2000L,
                )

            accountDao.upsertAccount(account)
            accountDao.upsertAccount(newerAccount)

            val accounts = accountDao.observeAccounts().first()

            assertEquals(
                listOf(newerAccount, account),
                accounts,
            )
        }

    @Test
    fun negativeBalanceIsStoredWithoutPrecisionLoss() =
        runTest {
            val negativeAccount =
                account.copy(
                    type = "CREDIT_CARD",
                    openingBalanceMinorUnits = -125_075L,
                )

            accountDao.upsertAccount(negativeAccount)

            assertEquals(
                negativeAccount,
                accountDao.getAccount(negativeAccount.id),
            )
        }
}
