package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.testing.FakeAccountRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveAccountBalancesUseCaseTest {
    private val accountRepository = FakeAccountRepository()
    private val transactionRepository = FakeTransactionRepository()

    private val useCase =
        ObserveAccountBalancesUseCase(
            accountRepository = accountRepository,
            transactionRepository = transactionRepository,
            calculateAccountBalancesUseCase =
                CalculateAccountBalancesUseCase(
                    calculateAccountBalanceUseCase =
                        CalculateAccountBalanceUseCase(),
                ),
        )

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val otherAccount =
        account.copy(
            id = "account-2",
            name = "Savings",
            openingBalance = Money(50_000L, "TRY"),
        )

    private val income =
        Transaction(
            id = "transaction-1",
            type = TransactionType.INCOME,
            amount = Money(25_000L, "TRY"),
            accountId = account.id,
            categoryId = "category-1",
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    @Test
    fun `valid balance is calculated`() =
        runTest {
            accountRepository.saveAccount(account)
            transactionRepository.saveTransaction(income)

            val balance = useCase().first().single()

            assertEquals(
                Money(125_000L, "TRY"),
                balance.currentBalance,
            )
        }

    @Test
    fun `overflow returns unavailable balance`() =
        runTest {
            accountRepository.saveAccount(
                account.copy(
                    openingBalance = Money(Long.MAX_VALUE, "TRY"),
                ),
            )

            transactionRepository.saveTransaction(income)

            assertNull(
                useCase().first().single().currentBalance,
            )
        }

    @Test
    fun `underflow returns unavailable balance`() =
        runTest {
            accountRepository.saveAccount(
                account.copy(
                    openingBalance = Money(Long.MIN_VALUE, "TRY"),
                ),
            )

            transactionRepository.saveTransaction(
                income.copy(type = TransactionType.EXPENSE),
            )

            assertNull(
                useCase().first().single().currentBalance,
            )
        }

    @Test
    fun `overflow does not affect other accounts`() =
        runTest {
            accountRepository.saveAccount(
                account.copy(
                    openingBalance = Money(Long.MAX_VALUE, "TRY"),
                ),
            )

            accountRepository.saveAccount(otherAccount)
            transactionRepository.saveTransaction(income)

            val balances =
                useCase()
                    .first()
                    .associateBy { it.account.id }

            assertNull(
                balances[account.id]?.currentBalance,
            )

            assertEquals(
                otherAccount.openingBalance,
                balances[otherAccount.id]?.currentBalance,
            )
        }

    @Test
    fun `currency mismatch returns unavailable balance`() =
        runTest {
            accountRepository.saveAccount(account)

            transactionRepository.saveTransaction(
                income.copy(amount = Money(25_000L, "USD")),
            )

            assertNull(
                useCase().first().single().currentBalance,
            )
        }

    @Test
    fun `observation recovers after overflowing transaction is deleted`() =
        runTest {
            accountRepository.saveAccount(
                account.copy(
                    openingBalance = Money(Long.MAX_VALUE, "TRY"),
                ),
            )

            transactionRepository.saveTransaction(income)

            val observedBalances = mutableListOf<Money?>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { balances ->
                    observedBalances.add(
                        balances.single().currentBalance,
                    )
                }
            }

            runCurrent()

            assertNull(observedBalances.last())

            transactionRepository.deleteTransaction(income.id)

            runCurrent()

            assertEquals(
                Money(Long.MAX_VALUE, "TRY"),
                observedBalances.last(),
            )
        }
}
