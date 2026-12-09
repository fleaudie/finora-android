package com.fleaudie.finora.feature.dashboard

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.usecase.CalculateAccountBalanceUseCase
import com.fleaudie.finora.domain.usecase.CalculateAccountBalancesUseCase
import com.fleaudie.finora.domain.usecase.CalculateDashboardSummaryUseCase
import com.fleaudie.finora.domain.usecase.ObserveDashboardPeriodUseCase
import com.fleaudie.finora.domain.usecase.ObserveDashboardUseCase
import com.fleaudie.finora.testing.FakeAccountRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val accountRepository = FakeAccountRepository()
    private val transactionRepository = FakeTransactionRepository()

    private lateinit var viewModel: DashboardViewModel

    private val now = Instant.parse("2026-12-09T12:00:00Z")

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = now.toEpochMilli(),
            updatedAt = now.toEpochMilli(),
        )

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun `initial state is loading`() =
        runTest {
            viewModel = createViewModel()

            assertEquals(
                DashboardUiState.Loading,
                viewModel.uiState.value,
            )
        }

    @Test
    fun `empty financial data produces empty state`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertTrue(
                viewModel.uiState.value is DashboardUiState.Empty,
            )
        }

    @Test
    fun `existing account produces content state`() =
        runTest {
            accountRepository.saveAccount(account)

            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            val state =
                viewModel.uiState.value as DashboardUiState.Content

            assertEquals(
                Money(100_000L, "TRY"),
                state.data.summary.currencySummaries
                    .single()
                    .totalBalance,
            )
        }

    @Test
    fun `creating first account changes empty state to content`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertTrue(
                viewModel.uiState.value is DashboardUiState.Empty,
            )

            accountRepository.saveAccount(account)

            runCurrent()

            assertTrue(
                viewModel.uiState.value is DashboardUiState.Content,
            )
        }

    @Test
    fun `observation failure produces error state`() =
        runTest {
            val repository =
                FailingAccountRepository(accountRepository)

            repository.shouldFailObservation = true

            viewModel = createViewModel(repository)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertEquals(
                DashboardUiState.Error,
                viewModel.uiState.value,
            )
        }

    @Test
    fun `retry recovers from observation failure`() =
        runTest {
            accountRepository.saveAccount(account)

            val repository =
                FailingAccountRepository(accountRepository)

            repository.shouldFailObservation = true

            viewModel = createViewModel(repository)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertEquals(
                DashboardUiState.Error,
                viewModel.uiState.value,
            )

            repository.shouldFailObservation = false

            viewModel.retry()

            runCurrent()

            assertTrue(
                viewModel.uiState.value is DashboardUiState.Content,
            )
        }

    @Test
    fun `retry returns error when observation still fails`() =
        runTest {
            val repository =
                FailingAccountRepository(accountRepository)

            repository.shouldFailObservation = true

            viewModel = createViewModel(repository)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertEquals(
                DashboardUiState.Error,
                viewModel.uiState.value,
            )

            viewModel.retry()

            runCurrent()

            assertEquals(
                DashboardUiState.Error,
                viewModel.uiState.value,
            )

            assertEquals(2, repository.observationAttempts)
        }

    private fun createViewModel(repository: AccountRepository = accountRepository): DashboardViewModel {
        val useCase =
            ObserveDashboardUseCase(
                accountRepository = repository,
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
                        zoneIdProvider = { ZoneOffset.UTC },
                    ),
            )

        return DashboardViewModel(
            observeDashboardUseCase = useCase,
            computationDispatcher = mainDispatcherRule.dispatcher,
        )
    }

    private class FailingAccountRepository(
        private val delegate: AccountRepository,
    ) : AccountRepository by delegate {
        var shouldFailObservation = false

        var observationAttempts = 0
            private set

        override fun observeAccounts(): Flow<List<Account>> =
            flow {
                observationAttempts++

                check(!shouldFailObservation) {
                    "Account observation failed."
                }

                emitAll(delegate.observeAccounts())
            }
    }
}
