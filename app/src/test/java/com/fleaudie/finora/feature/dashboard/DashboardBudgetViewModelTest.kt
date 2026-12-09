package com.fleaudie.finora.feature.dashboard

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.DashboardPeriod
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.repository.BudgetRepository
import com.fleaudie.finora.domain.usecase.CalculateBudgetProgressUseCase
import com.fleaudie.finora.domain.usecase.ObserveBudgetProgressUseCase
import com.fleaudie.finora.testing.FakeBudgetRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardBudgetViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val budgetRepository = FakeBudgetRepository()
    private val transactionRepository = FakeTransactionRepository()

    private lateinit var viewModel: DashboardBudgetViewModel

    private val month = YearMonth.of(2026, 12)
    private val zoneId = ZoneId.of("UTC")

    private val period =
        DashboardPeriod(
            yearMonth = month,
            zoneId = zoneId,
        )

    private val timestamp =
        Instant.parse("2026-12-15T12:00:00Z").toEpochMilli()

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = "food",
            month = month,
            amount = Money(10_000L, "TRY"),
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
                DashboardBudgetUiState.Loading,
                viewModel.uiState.value,
            )
        }

    @Test
    fun `selected period without budgets produces empty content`() =
        runTest {
            viewModel = createViewModel()

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            val state = content()

            assertEquals(0, state.totalCount)
            assertEquals(0, state.normalCount)
            assertEquals(0, state.warningCount)
            assertEquals(0, state.limitReachedCount)
            assertEquals(0, state.exceededCount)
        }

    @Test
    fun `existing budget produces correct summary`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            viewModel = createViewModel()

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            val state = content()

            assertEquals(1, state.totalCount)
            assertEquals(1, state.normalCount)
            assertEquals(0, state.warningCount)
            assertEquals(0, state.exceededCount)
        }

    @Test
    fun `summary counts each budget status correctly`() =
        runTest {
            val warningBudget =
                budget.copy(
                    id = "warning-budget",
                    categoryId = "transport",
                )

            val limitBudget =
                budget.copy(
                    id = "limit-budget",
                    categoryId = "shopping",
                )

            val exceededBudget =
                budget.copy(
                    id = "exceeded-budget",
                    categoryId = "entertainment",
                )

            budgetRepository.setBudgets(
                listOf(
                    budget,
                    warningBudget,
                    limitBudget,
                    exceededBudget,
                ),
            )

            transactionRepository.saveTransaction(
                expense("warning", warningBudget.categoryId, 8_000L),
            )

            transactionRepository.saveTransaction(
                expense("limit", limitBudget.categoryId, 10_000L),
            )

            transactionRepository.saveTransaction(
                expense("exceeded", exceededBudget.categoryId, 12_000L),
            )

            viewModel = createViewModel()

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            val state = content()

            assertEquals(4, state.totalCount)
            assertEquals(1, state.normalCount)
            assertEquals(1, state.warningCount)
            assertEquals(1, state.limitReachedCount)
            assertEquals(1, state.exceededCount)
        }

    @Test
    fun `changing period updates budget summary`() =
        runTest {
            val nextBudget =
                budget.copy(
                    id = "next-budget",
                    month = month.plusMonths(1),
                )

            budgetRepository.setBudgets(
                listOf(budget, nextBudget),
            )

            viewModel = createViewModel()

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            assertEquals(
                budget,
                content().budgets.single().budget,
            )

            viewModel.selectPeriod(
                period.copy(yearMonth = month.plusMonths(1)),
            )

            runCurrent()

            assertEquals(
                nextBudget,
                content().budgets.single().budget,
            )
        }

    @Test
    fun `budget creation and deletion update summary`() =
        runTest {
            viewModel = createViewModel()

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            assertEquals(0, content().totalCount)

            budgetRepository.saveBudget(budget)

            runCurrent()

            assertEquals(1, content().totalCount)

            budgetRepository.deleteBudget(budget.id)

            runCurrent()

            assertEquals(0, content().totalCount)
        }

    @Test
    fun `transaction changes update status counts`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            viewModel = createViewModel()

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            assertEquals(1, content().normalCount)

            transactionRepository.saveTransaction(
                expense("expense-1", budget.categoryId, 8_000L),
            )

            runCurrent()

            assertEquals(0, content().normalCount)
            assertEquals(1, content().warningCount)

            transactionRepository.saveTransaction(
                expense("expense-1", budget.categoryId, 12_000L),
            )

            runCurrent()

            assertEquals(0, content().warningCount)
            assertEquals(1, content().exceededCount)

            transactionRepository.deleteTransaction("expense-1")

            runCurrent()

            assertEquals(1, content().normalCount)
            assertEquals(0, content().exceededCount)
        }

    @Test
    fun `repository failure produces error state`() =
        runTest {
            val failingRepository =
                FailingBudgetRepository(budgetRepository)

            viewModel = createViewModel(failingRepository)

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            assertEquals(
                DashboardBudgetUiState.Error,
                viewModel.uiState.value,
            )
        }

    @Test
    fun `retry recovers from repository failure`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            val failingRepository =
                FailingBudgetRepository(budgetRepository)

            viewModel = createViewModel(failingRepository)

            observeState()

            viewModel.selectPeriod(period)

            runCurrent()

            assertEquals(
                DashboardBudgetUiState.Error,
                viewModel.uiState.value,
            )

            failingRepository.shouldFail = false

            viewModel.retry()

            runCurrent()

            assertEquals(1, content().totalCount)
            assertEquals(1, content().normalCount)
        }

    private fun TestScope.observeState() {
        backgroundScope.launch(
            UnconfinedTestDispatcher(testScheduler),
        ) {
            viewModel.uiState.collect {}
        }
    }

    private fun content(): DashboardBudgetUiState.Content = viewModel.uiState.value as DashboardBudgetUiState.Content

    private fun createViewModel(repository: BudgetRepository = budgetRepository): DashboardBudgetViewModel =
        DashboardBudgetViewModel(
            observeBudgetProgressUseCase =
                ObserveBudgetProgressUseCase(
                    budgetRepository = repository,
                    transactionRepository = transactionRepository,
                    calculateBudgetProgressUseCase =
                        CalculateBudgetProgressUseCase(),
                ),
            computationDispatcher = mainDispatcherRule.dispatcher,
        )

    private fun expense(
        id: String,
        categoryId: String,
        amount: Long,
    ): Transaction =
        Transaction(
            id = id,
            type = TransactionType.EXPENSE,
            amount = Money(amount, "TRY"),
            accountId = "account-1",
            categoryId = categoryId,
            note = "",
            occurredAt = timestamp,
            createdAt = timestamp,
            updatedAt = timestamp,
        )

    private class FailingBudgetRepository(
        private val delegate: BudgetRepository,
    ) : BudgetRepository by delegate {
        var shouldFail = true

        override fun observeBudgetsByMonth(month: YearMonth): Flow<List<Budget>> =
            flow {
                check(!shouldFail) {
                    "Budget observation failed"
                }

                emitAll(delegate.observeBudgetsByMonth(month))
            }
    }
}
