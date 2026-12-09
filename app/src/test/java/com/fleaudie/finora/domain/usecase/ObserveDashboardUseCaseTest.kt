package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.DashboardData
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
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveDashboardUseCaseTest {
    private val accountRepository = FakeAccountRepository()
    private val transactionRepository = FakeTransactionRepository()

    private val now =
        Instant.parse("2026-12-09T12:00:00Z")

    private val useCase =
        ObserveDashboardUseCase(
            accountRepository = accountRepository,
            transactionRepository = transactionRepository,
            calculateAccountBalancesUseCase =
                CalculateAccountBalancesUseCase(
                    CalculateAccountBalanceUseCase(),
                ),
            calculateDashboardSummaryUseCase =
                CalculateDashboardSummaryUseCase(),
            observeDashboardPeriodUseCase =
                ObserveDashboardPeriodUseCase(
                    clock = Clock.fixed(now, ZoneOffset.UTC),
                    zoneIdProvider = { ZoneId.of("UTC") },
                ),
        )

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = now.toEpochMilli(),
            updatedAt = now.toEpochMilli(),
        )

    private val income =
        Transaction(
            id = "income-1",
            type = TransactionType.INCOME,
            amount = Money(25_000L, "TRY"),
            accountId = account.id,
            categoryId = "category-1",
            occurredAt = now.toEpochMilli(),
            createdAt = now.toEpochMilli(),
            updatedAt = now.toEpochMilli(),
        )

    @Test
    fun `returns empty dashboard without financial data`() =
        runTest {
            val result = useCase().first()

            assertEquals(
                YearMonth.of(2026, 12),
                result.period.yearMonth,
            )

            assertTrue(result.summary.accountBalances.isEmpty())
            assertTrue(result.summary.currencySummaries.isEmpty())
            assertTrue(result.summary.recentTransactions.isEmpty())
        }

    @Test
    fun `calculates balance and monthly income from same transaction list`() =
        runTest {
            accountRepository.saveAccount(account)
            transactionRepository.saveTransaction(income)

            val result = useCase().first().summary
            val currencySummary = result.currencySummaries.single()

            assertEquals(
                Money(125_000L, "TRY"),
                result.accountBalances.single().currentBalance,
            )

            assertEquals(
                Money(125_000L, "TRY"),
                currencySummary.totalBalance,
            )

            assertEquals(
                Money(25_000L, "TRY"),
                currencySummary.monthlyIncome,
            )

            assertEquals(
                income,
                result.recentTransactions.single(),
            )
        }

    @Test
    fun `reacts to transaction creation update and deletion`() =
        runTest {
            accountRepository.saveAccount(account)

            val observed = mutableListOf<DashboardData>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { observed.add(it) }
            }

            runCurrent()

            assertEquals(
                Money(100_000L, "TRY"),
                observed
                    .last()
                    .summary.currencySummaries
                    .single()
                    .totalBalance,
            )

            transactionRepository.saveTransaction(income)

            runCurrent()

            assertEquals(
                Money(125_000L, "TRY"),
                observed
                    .last()
                    .summary.currencySummaries
                    .single()
                    .totalBalance,
            )

            transactionRepository.saveTransaction(
                income.copy(amount = Money(50_000L, "TRY")),
            )

            runCurrent()

            assertEquals(
                Money(150_000L, "TRY"),
                observed
                    .last()
                    .summary.currencySummaries
                    .single()
                    .totalBalance,
            )

            transactionRepository.deleteTransaction(income.id)

            runCurrent()

            val summary = observed.last().summary

            assertEquals(
                Money(100_000L, "TRY"),
                summary.currencySummaries.single().totalBalance,
            )

            assertEquals(
                Money(0L, "TRY"),
                summary.currencySummaries.single().monthlyIncome,
            )

            assertTrue(summary.recentTransactions.isEmpty())
        }

    @Test
    fun `includes previous month transactions in balance but not monthly income`() =
        runTest {
            accountRepository.saveAccount(account)

            transactionRepository.saveTransaction(
                income.copy(
                    occurredAt =
                        Instant
                            .parse("2026-11-30T12:00:00Z")
                            .toEpochMilli(),
                ),
            )

            val summary =
                useCase()
                    .first()
                    .summary
                    .currencySummaries
                    .single()

            assertEquals(
                Money(125_000L, "TRY"),
                summary.totalBalance,
            )

            assertEquals(
                Money(0L, "TRY"),
                summary.monthlyIncome,
            )
        }

    @Test
    fun `preserves unavailable balance without terminating observation`() =
        runTest {
            accountRepository.saveAccount(
                account.copy(
                    openingBalance = Money(Long.MAX_VALUE, "TRY"),
                ),
            )

            transactionRepository.saveTransaction(income)

            val observed = mutableListOf<DashboardData>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { observed.add(it) }
            }

            runCurrent()

            assertNull(
                observed
                    .last()
                    .summary.currencySummaries
                    .single()
                    .totalBalance,
            )

            transactionRepository.deleteTransaction(income.id)

            runCurrent()

            assertEquals(
                Money(Long.MAX_VALUE, "TRY"),
                observed
                    .last()
                    .summary.currencySummaries
                    .single()
                    .totalBalance,
            )
        }

    @Test
    fun `archiving account preserves total balance`() =
        runTest {
            accountRepository.saveAccount(account)

            val observed = mutableListOf<DashboardData>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { observed.add(it) }
            }

            runCurrent()

            accountRepository.archiveAccount(
                id = account.id,
                updatedAt = now.toEpochMilli(),
            )

            runCurrent()

            val summary = observed.last().summary

            assertTrue(
                summary.accountBalances
                    .single()
                    .account.isArchived,
            )

            assertEquals(
                Money(100_000L, "TRY"),
                summary.currencySummaries.single().totalBalance,
            )
        }
}
