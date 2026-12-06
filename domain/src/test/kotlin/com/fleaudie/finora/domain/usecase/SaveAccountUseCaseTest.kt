package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveAccountUseCaseTest {
    private val repository = RecordingAccountRepository()
    private val useCase = SaveAccountUseCase(repository)

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100000L, "TRY"),
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    @Test
    fun `valid account is saved`() =
        runTest {
            useCase(account)

            assertEquals(account, repository.savedAccount)
        }

    @Test
    fun `account name is trimmed before saving`() =
        runTest {
            useCase(account.copy(name = "  Savings  "))

            assertEquals(
                "Savings",
                repository.savedAccount?.name,
            )
        }

    @Test
    fun `account name at maximum length is accepted`() =
        runTest {
            val name =
                "A".repeat(SaveAccountUseCase.MAX_NAME_LENGTH)

            useCase(account.copy(name = name))

            assertEquals(name, repository.savedAccount?.name)
        }

    @Test
    fun `account name exceeding maximum length is rejected`() =
        runTest {
            val name =
                "A".repeat(SaveAccountUseCase.MAX_NAME_LENGTH + 1)

            val result =
                runCatching {
                    useCase(account.copy(name = name))
                }

            assertTrue(
                result.exceptionOrNull() is IllegalArgumentException,
            )
            assertNull(repository.savedAccount)
        }

    @Test
    fun `invalid currency is rejected`() =
        runTest {
            val result =
                runCatching {
                    useCase(
                        account.copy(
                            openingBalance = Money(100L, "ZZZ"),
                        ),
                    )
                }

            assertTrue(
                result.exceptionOrNull() is IllegalArgumentException,
            )
            assertNull(repository.savedAccount)
        }

    @Test
    fun `negative opening balance is accepted`() =
        runTest {
            val negativeAccount =
                account.copy(
                    openingBalance = Money(-50000L, "TRY"),
                )

            useCase(negativeAccount)

            assertEquals(
                negativeAccount,
                repository.savedAccount,
            )
        }
}

private class RecordingAccountRepository : AccountRepository {
    var savedAccount: Account? = null
        private set

    override fun observeAccounts(): Flow<List<Account>> = flowOf(listOfNotNull(savedAccount))

    override fun observeAccount(id: String): Flow<Account?> = flowOf(savedAccount?.takeIf { it.id == id })

    override suspend fun getAccount(id: String): Account? = savedAccount?.takeIf { it.id == id }

    override suspend fun saveAccount(account: Account) {
        savedAccount = account
    }

    override suspend fun archiveAccount(
        id: String,
        updatedAt: Long,
    ) {
        error("Archive is not supported by this test repository.")
    }

    override suspend fun restoreAccount(
        id: String,
        updatedAt: Long,
    ) {
        error("Restore is not supported by this test repository.")
    }
}
