package com.fleaudie.finora.feature.budget

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.BudgetStatus
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.CalculateBudgetProgressUseCase
import com.fleaudie.finora.domain.usecase.DeleteBudgetUseCase
import com.fleaudie.finora.domain.usecase.ObserveBudgetProgressUseCase
import com.fleaudie.finora.domain.usecase.SaveBudgetUseCase
import com.fleaudie.finora.testing.FakeAccountRepository
import com.fleaudie.finora.testing.FakeBudgetRepository
import com.fleaudie.finora.testing.FakeCategoryRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val budgetRepository = FakeBudgetRepository()
    private val categoryRepository = FakeCategoryRepository()
    private val accountRepository = FakeAccountRepository()
    private val transactionRepository = FakeTransactionRepository()

    private lateinit var viewModel: BudgetViewModel

    private val month = YearMonth.of(2026, 12)
    private val zoneId = ZoneId.of("UTC")

    private val timestamp =
        Instant.parse("2026-12-15T12:00:00Z").toEpochMilli()

    private val category =
        Category(
            id = "food",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = timestamp,
            updatedAt = timestamp,
        )

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = category.id,
            month = month,
            amount = Money(10_000L, "TRY"),
        )

    private val expense =
        Transaction(
            id = "transaction-1",
            type = TransactionType.EXPENSE,
            amount = Money(5_000L, "TRY"),
            accountId = "account-1",
            categoryId = category.id,
            note = "",
            occurredAt = timestamp,
            createdAt = timestamp,
            updatedAt = timestamp,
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

            assertTrue(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `empty repository produces empty state`() =
        runTest {
            initializeViewModel()

            runCurrent()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertFalse(state.hasLoadError)
            assertTrue(state.isEmpty)
        }

    @Test
    fun `existing budget is displayed`() =
        runTest {
            budgetRepository.saveBudget(budget)

            initializeViewModel()

            runCurrent()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertFalse(state.isEmpty)
            assertEquals(budget, state.budgets.single().budget)
        }

    @Test
    fun `next month action changes selected month`() =
        runTest {
            initializeViewModel()

            runCurrent()

            viewModel.onAction(BudgetUiAction.NextMonth)

            runCurrent()

            assertEquals(
                month.plusMonths(1),
                viewModel.uiState.value.selectedMonth,
            )
        }

    @Test
    fun `previous month action changes selected month`() =
        runTest {
            initializeViewModel()

            runCurrent()

            viewModel.onAction(BudgetUiAction.PreviousMonth)

            runCurrent()

            assertEquals(
                month.minusMonths(1),
                viewModel.uiState.value.selectedMonth,
            )
        }

    @Test
    fun `month selection displays matching budgets only`() =
        runTest {
            val nextBudget =
                budget.copy(
                    id = "budget-next",
                    month = month.plusMonths(1),
                )

            budgetRepository.setBudgets(
                listOf(budget, nextBudget),
            )

            initializeViewModel()

            runCurrent()

            assertEquals(
                budget,
                viewModel.uiState.value.budgets
                    .single()
                    .budget,
            )

            viewModel.onAction(BudgetUiAction.NextMonth)

            runCurrent()

            assertEquals(
                nextBudget,
                viewModel.uiState.value.budgets
                    .single()
                    .budget,
            )
        }

    @Test
    fun `month cannot change while form is open`() =
        runTest {
            initializeViewModel()

            runCurrent()

            viewModel.onAction(BudgetUiAction.OpenCreateForm)
            viewModel.onAction(BudgetUiAction.NextMonth)

            runCurrent()

            assertEquals(
                month,
                viewModel.uiState.value.selectedMonth,
            )
            assertNotNull(viewModel.uiState.value.form)
        }

    @Test
    fun `valid budget form is saved`() =
        runTest {
            initializeViewModel()

            runCurrent()

            openCreateForm("100")

            viewModel.onAction(BudgetUiAction.SaveBudget)

            runCurrent()

            val state = viewModel.uiState.value

            assertNull(state.form)
            assertFalse(state.isSaving)
            assertFalse(state.hasOperationError)
            assertEquals(1, state.budgets.size)
            assertEquals(
                Money(10_000L, "TRY"),
                state.budgets
                    .single()
                    .budget.amount,
            )
            assertEquals(1, budgetRepository.saveCallCount)
        }

    @Test
    fun `invalid amount keeps form open`() =
        runTest {
            initializeViewModel()

            runCurrent()

            openCreateForm("0")

            viewModel.onAction(BudgetUiAction.SaveBudget)

            runCurrent()

            val state = viewModel.uiState.value

            assertTrue(
                requireNotNull(state.form).hasValidationError,
            )
            assertFalse(state.isSaving)
            assertEquals(0, budgetRepository.saveCallCount)
        }

    @Test
    fun `duplicate budget is rejected before persistence`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            initializeViewModel()

            runCurrent()

            openCreateForm("200")

            viewModel.onAction(BudgetUiAction.SaveBudget)

            runCurrent()

            val state = viewModel.uiState.value

            assertTrue(
                requireNotNull(state.form).hasValidationError,
            )
            assertEquals(1, state.budgets.size)
            assertEquals(0, budgetRepository.saveCallCount)
        }

    @Test
    fun `editing budget preserves identity`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            initializeViewModel()

            runCurrent()

            viewModel.onAction(
                BudgetUiAction.OpenEditForm(budget),
            )

            viewModel.onAction(
                BudgetUiAction.AmountChanged("250"),
            )

            viewModel.onAction(BudgetUiAction.SaveBudget)

            runCurrent()

            val updated =
                requireNotNull(
                    budgetRepository.getBudget(budget.id),
                )

            assertEquals(budget.id, updated.id)
            assertEquals(Money(25_000L, "TRY"), updated.amount)
            assertNull(viewModel.uiState.value.form)
        }

    @Test
    fun `save failure preserves form and exposes error`() =
        runTest {
            initializeViewModel()

            runCurrent()

            budgetRepository.saveException =
                IllegalStateException("Save failed")

            openCreateForm("100")

            viewModel.onAction(BudgetUiAction.SaveBudget)

            runCurrent()

            val state = viewModel.uiState.value

            assertTrue(state.hasOperationError)
            assertFalse(state.isSaving)
            assertNotNull(state.form)
            assertTrue(state.budgets.isEmpty())
        }

    @Test
    fun `failed save can be retried successfully`() =
        runTest {
            initializeViewModel()

            runCurrent()

            budgetRepository.saveException =
                IllegalStateException("Save failed")

            openCreateForm("100")

            viewModel.onAction(BudgetUiAction.SaveBudget)

            runCurrent()

            assertTrue(viewModel.uiState.value.hasOperationError)

            budgetRepository.saveException = null

            viewModel.onAction(BudgetUiAction.SaveBudget)

            runCurrent()

            val state = viewModel.uiState.value

            assertFalse(state.hasOperationError)
            assertFalse(state.isSaving)
            assertNull(state.form)
            assertEquals(1, state.budgets.size)
        }

    @Test
    fun `confirmed deletion removes budget`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            initializeViewModel()

            runCurrent()

            viewModel.onAction(
                BudgetUiAction.RequestDeletion(budget),
            )

            viewModel.onAction(BudgetUiAction.ConfirmDeletion)

            runCurrent()

            val state = viewModel.uiState.value

            assertTrue(state.budgets.isEmpty())
            assertNull(state.pendingDeletion)
            assertFalse(state.isDeleting)
            assertNull(budgetRepository.getBudget(budget.id))
        }

    @Test
    fun `deletion failure preserves budget and dialog`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            initializeViewModel()

            runCurrent()

            budgetRepository.deleteException =
                IllegalStateException("Delete failed")

            viewModel.onAction(
                BudgetUiAction.RequestDeletion(budget),
            )

            viewModel.onAction(BudgetUiAction.ConfirmDeletion)

            runCurrent()

            val state = viewModel.uiState.value

            assertTrue(state.hasOperationError)
            assertFalse(state.isDeleting)
            assertEquals(budget, state.pendingDeletion)
            assertEquals(budget, budgetRepository.getBudget(budget.id))
        }

    @Test
    fun `transaction changes update budget progress`() =
        runTest {
            budgetRepository.setBudgets(listOf(budget))

            initializeViewModel()

            runCurrent()

            transactionRepository.saveTransaction(expense)

            runCurrent()

            val progress =
                viewModel.uiState.value.budgets
                    .single()

            assertEquals(Money(5_000L, "TRY"), progress.spentAmount)
            assertEquals(50.0, progress.usagePercentage, 0.000001)
            assertEquals(BudgetStatus.NORMAL, progress.status)

            transactionRepository.saveTransaction(
                expense.copy(amount = Money(12_000L, "TRY")),
            )

            runCurrent()

            assertEquals(
                BudgetStatus.EXCEEDED,
                viewModel.uiState.value.budgets
                    .single()
                    .status,
            )
        }

    private suspend fun initializeViewModel() {
        categoryRepository.saveCategory(category)

        viewModel = createViewModel()

        viewModel.onAction(
            BudgetUiAction.SelectMonth(month),
        )
    }

    private fun openCreateForm(amount: String) {
        viewModel.onAction(BudgetUiAction.OpenCreateForm)

        viewModel.onAction(
            BudgetUiAction.AmountChanged(amount),
        )
    }

    private fun createViewModel(): BudgetViewModel =
        BudgetViewModel(
            observeBudgetProgressUseCase =
                ObserveBudgetProgressUseCase(
                    budgetRepository = budgetRepository,
                    transactionRepository = transactionRepository,
                    calculateBudgetProgressUseCase =
                        CalculateBudgetProgressUseCase(),
                ),
            saveBudgetUseCase =
                SaveBudgetUseCase(
                    repository = budgetRepository,
                    categoryRepository = categoryRepository,
                ),
            deleteBudgetUseCase =
                DeleteBudgetUseCase(budgetRepository),
            categoryRepository = categoryRepository,
            accountRepository = accountRepository,
            computationDispatcher = mainDispatcherRule.dispatcher,
            zoneId = zoneId,
        )
}
