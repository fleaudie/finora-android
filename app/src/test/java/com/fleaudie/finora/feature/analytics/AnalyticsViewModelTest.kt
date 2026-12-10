package com.fleaudie.finora.feature.analytics

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.repository.TransactionRepository
import com.fleaudie.finora.domain.usecase.CalculateAnalyticsUseCase
import com.fleaudie.finora.domain.usecase.ObserveAnalyticsUseCase
import com.fleaudie.finora.testing.FakeCategoryRepository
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
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val transactionRepository = FakeTransactionRepository()
    private val categoryRepository = FakeCategoryRepository()

    private lateinit var viewModel: AnalyticsViewModel

    private val now =
        Instant.parse("2026-12-10T12:00:00Z")

    private val currentMonth = YearMonth.of(2026, 12)

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun `initial state is loading for current month`() =
        runTest {
            viewModel = createViewModel()

            val state = viewModel.uiState.value

            assertTrue(state is AnalyticsUiState.Loading)

            assertEquals(
                currentMonth,
                YearMonth.from(state.period.startDate),
            )
        }

    @Test
    fun `returns empty state without transactions`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertTrue(
                viewModel.uiState.value is AnalyticsUiState.Empty,
            )
        }

    @Test
    fun `returns content state with financial transactions`() =
        runTest {
            transactionRepository.saveTransaction(
                transaction("expense"),
            )

            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            val state =
                viewModel.uiState.value as AnalyticsUiState.Content

            assertEquals("TRY", state.selectedCurrencyCode)

            assertEquals(
                Money(10_000L, "TRY"),
                state.selectedAnalytics.summary.totalExpense,
            )
        }

    @Test
    fun `reacts to newly created transaction`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertTrue(
                viewModel.uiState.value is AnalyticsUiState.Empty,
            )

            transactionRepository.saveTransaction(
                transaction("expense"),
            )

            runCurrent()

            assertTrue(
                viewModel.uiState.value is AnalyticsUiState.Content,
            )
        }

    @Test
    fun `supports currency selection`() =
        runTest {
            transactionRepository.saveTransaction(
                transaction("try"),
            )

            transactionRepository.saveTransaction(
                transaction(
                    id = "usd",
                    currencyCode = "USD",
                    amount = 20_000L,
                ),
            )

            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            viewModel.onAction(
                AnalyticsAction.SelectCurrency("USD"),
            )

            runCurrent()

            val state =
                viewModel.uiState.value as AnalyticsUiState.Content

            assertEquals("USD", state.selectedCurrencyCode)

            assertEquals(
                Money(20_000L, "USD"),
                state.selectedAnalytics.summary.totalExpense,
            )
        }

    @Test
    fun `ignores unavailable currency selection`() =
        runTest {
            transactionRepository.saveTransaction(
                transaction("try"),
            )

            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            viewModel.onAction(
                AnalyticsAction.SelectCurrency("EUR"),
            )

            runCurrent()

            val state =
                viewModel.uiState.value as AnalyticsUiState.Content

            assertEquals("TRY", state.selectedCurrencyCode)
        }

    @Test
    fun `falls back when selected currency is removed`() =
        runTest {
            transactionRepository.saveTransaction(
                transaction("try"),
            )

            transactionRepository.saveTransaction(
                transaction(
                    id = "usd",
                    currencyCode = "USD",
                ),
            )

            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            viewModel.onAction(
                AnalyticsAction.SelectCurrency("USD"),
            )

            runCurrent()

            transactionRepository.deleteTransaction("usd")
            runCurrent()

            val state =
                viewModel.uiState.value as AnalyticsUiState.Content

            assertEquals("TRY", state.selectedCurrencyCode)
        }

    @Test
    fun `supports previous and next month navigation`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            viewModel.onAction(AnalyticsAction.PreviousMonth)
            runCurrent()

            assertEquals(
                YearMonth.of(2026, 11),
                YearMonth.from(
                    viewModel.uiState.value.period.startDate,
                ),
            )

            viewModel.onAction(AnalyticsAction.NextMonth)
            runCurrent()

            assertEquals(
                currentMonth,
                YearMonth.from(
                    viewModel.uiState.value.period.startDate,
                ),
            )
        }

    @Test
    fun `supports explicit month selection`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            viewModel.onAction(
                AnalyticsAction.SelectMonth(
                    YearMonth.of(2026, 8),
                ),
            )

            runCurrent()

            assertEquals(
                LocalDate.of(2026, 8, 1),
                viewModel.uiState.value.period.startDate,
            )

            assertEquals(
                LocalDate.of(2026, 8, 31),
                viewModel.uiState.value.period.endDateInclusive,
            )
        }

    @Test
    fun `supports custom date range selection`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            val start = LocalDate.of(2026, 11, 10)
            val end = LocalDate.of(2026, 12, 5)

            viewModel.onAction(
                AnalyticsAction.SelectDateRange(
                    startDate = start,
                    endDateInclusive = end,
                ),
            )

            runCurrent()

            assertEquals(
                start,
                viewModel.uiState.value.period.startDate,
            )

            assertEquals(
                end,
                viewModel.uiState.value.period.endDateInclusive,
            )
        }

    @Test
    fun `ignores invalid custom date range`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            val originalPeriod =
                viewModel.uiState.value.period

            viewModel.onAction(
                AnalyticsAction.SelectDateRange(
                    startDate = LocalDate.of(2026, 12, 20),
                    endDateInclusive = LocalDate.of(2026, 12, 10),
                ),
            )

            runCurrent()

            assertEquals(
                originalPeriod,
                viewModel.uiState.value.period,
            )
        }

    @Test
    fun `reset restores current month`() =
        runTest {
            viewModel = createViewModel()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            viewModel.onAction(
                AnalyticsAction.SelectMonth(
                    YearMonth.of(2026, 5),
                ),
            )

            runCurrent()

            viewModel.onAction(AnalyticsAction.ResetPeriod)
            runCurrent()

            assertEquals(
                currentMonth,
                YearMonth.from(
                    viewModel.uiState.value.period.startDate,
                ),
            )
        }

    @Test
    fun `returns error and recovers after retry`() =
        runTest {
            var shouldFail = true

            val failingRepository =
                object : TransactionRepository by transactionRepository {
                    override fun observeTransactions(): Flow<List<Transaction>> =
                        flow {
                            check(!shouldFail) {
                                "Simulated repository failure."
                            }

                            emitAll(
                                transactionRepository.observeTransactions(),
                            )
                        }
                }

            viewModel = createViewModel(failingRepository)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                viewModel.uiState.collect {}
            }

            runCurrent()

            assertTrue(
                viewModel.uiState.value is AnalyticsUiState.Error,
            )

            shouldFail = false

            viewModel.onAction(AnalyticsAction.Retry)
            runCurrent()

            assertTrue(
                viewModel.uiState.value is AnalyticsUiState.Empty,
            )
        }

    private fun createViewModel(repository: TransactionRepository = transactionRepository): AnalyticsViewModel =
        AnalyticsViewModel(
            observeAnalyticsUseCase =
                ObserveAnalyticsUseCase(
                    transactionRepository = repository,
                    categoryRepository = categoryRepository,
                    calculateAnalyticsUseCase = CalculateAnalyticsUseCase(),
                ),
            computationDispatcher = mainDispatcherRule.dispatcher,
            clock = Clock.fixed(now, ZoneOffset.UTC),
            zoneId = ZoneOffset.UTC,
        )

    private fun transaction(
        id: String,
        currencyCode: String = "TRY",
        amount: Long = 10_000L,
    ): Transaction =
        Transaction(
            id = id,
            type = TransactionType.EXPENSE,
            amount = Money(amount, currencyCode),
            accountId = "account-1",
            categoryId = "category-1",
            occurredAt = now.toEpochMilli(),
            createdAt = now.toEpochMilli(),
            updatedAt = now.toEpochMilli(),
        )
}
