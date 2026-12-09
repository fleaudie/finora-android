package com.fleaudie.finora.feature.transactions

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.DeleteTransactionUseCase
import com.fleaudie.finora.domain.usecase.SaveTransactionUseCase
import com.fleaudie.finora.testing.FakeAccountRepository
import com.fleaudie.finora.testing.FakeCategoryRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var accountRepository: FakeAccountRepository
    private lateinit var categoryRepository: FakeCategoryRepository
    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var viewModel: TransactionsViewModel

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val destination =
        account.copy(
            id = "account-2",
            name = "Savings",
        )

    private val category =
        Category(
            id = "category-1",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val expense =
        Transaction(
            id = "transaction-1",
            type = TransactionType.EXPENSE,
            amount = Money(25_000L, "TRY"),
            accountId = account.id,
            categoryId = category.id,
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    @Before
    fun setUp() {
        accountRepository = FakeAccountRepository()
        categoryRepository = FakeCategoryRepository()
        transactionRepository = FakeTransactionRepository()

        viewModel =
            TransactionsViewModel(
                transactionRepository = transactionRepository,
                accountRepository = accountRepository,
                categoryRepository = categoryRepository,
                saveTransactionUseCase =
                    SaveTransactionUseCase(
                        repository = transactionRepository,
                        accountRepository = accountRepository,
                        categoryRepository = categoryRepository,
                    ),
                deleteTransactionUseCase =
                    DeleteTransactionUseCase(transactionRepository),
            )
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `initial state loads repository data`() =
        runTest {
            seedData()
            transactionRepository.saveTransaction(expense)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(listOf(account, destination), state.accounts)
            assertEquals(listOf(category), state.categories)
            assertEquals(listOf(expense), state.transactions)
        }

    @Test
    fun `create form selects first active account`() =
        runTest {
            seedData()
            advanceUntilIdle()

            viewModel.openCreateForm()

            val form = requireNotNull(viewModel.uiState.value.form)

            assertEquals(TransactionType.EXPENSE, form.type)
            assertEquals(account.id, form.accountId)
            assertFalse(form.isEditing)
        }

    @Test
    fun `create form excludes archived accounts`() =
        runTest {
            accountRepository.saveAccount(
                account.copy(isArchived = true),
            )
            accountRepository.saveAccount(destination)

            advanceUntilIdle()

            viewModel.openCreateForm()

            assertEquals(
                destination.id,
                viewModel.uiState.value.form
                    ?.accountId,
            )
        }

    @Test
    fun `closing form clears form state`() =
        runTest {
            advanceUntilIdle()

            viewModel.openCreateForm()
            viewModel.closeForm()

            assertNull(viewModel.uiState.value.form)
        }

    @Test
    fun `valid expense is saved and form closes`() =
        runTest {
            seedData()
            advanceUntilIdle()

            prepareExpenseForm()

            viewModel.saveTransaction()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            val saved = state.transactions.single()

            assertEquals(TransactionType.EXPENSE, saved.type)
            assertEquals(Money(25_000L, "TRY"), saved.amount)
            assertEquals(category.id, saved.categoryId)
            assertEquals(account.id, saved.accountId)
            assertNull(state.form)
            assertFalse(state.isSaving)
            assertFalse(state.hasError)
        }

    @Test
    fun `invalid form is not saved`() =
        runTest {
            seedData()
            advanceUntilIdle()

            viewModel.openCreateForm()
            viewModel.saveTransaction()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(
                requireNotNull(state.form).hasValidationError,
            )
            assertTrue(state.transactions.isEmpty())
            assertFalse(state.isSaving)
        }

    @Test
    fun `save failure preserves form and exposes error`() =
        runTest {
            seedData()
            advanceUntilIdle()

            prepareExpenseForm()
            transactionRepository.shouldFailWrites = true

            viewModel.saveTransaction()
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(state.hasError)
            assertFalse(state.isSaving)
            assertNotNull(state.form)
            assertTrue(state.transactions.isEmpty())
        }

    @Test
    fun `editing transaction preserves identity`() =
        runTest {
            seedData()
            transactionRepository.saveTransaction(expense)
            advanceUntilIdle()

            viewModel.openEditForm(expense)

            viewModel.onFormEvent(
                TransactionFormEvent.AmountChanged("500"),
            )

            viewModel.saveTransaction()
            advanceUntilIdle()

            val saved =
                viewModel.uiState.value.transactions
                    .single()

            assertEquals(expense.id, saved.id)
            assertEquals(expense.createdAt, saved.createdAt)
            assertEquals(Money(50_000L, "TRY"), saved.amount)
            assertNull(viewModel.uiState.value.form)
        }

    @Test
    fun `transfer is saved without category`() =
        runTest {
            seedData()
            advanceUntilIdle()

            viewModel.openCreateForm(TransactionType.TRANSFER)

            viewModel.onFormEvent(
                TransactionFormEvent.AmountChanged("100"),
            )
            viewModel.onFormEvent(
                TransactionFormEvent.DestinationAccountChanged(
                    destination.id,
                ),
            )

            viewModel.saveTransaction()
            advanceUntilIdle()

            val saved =
                viewModel.uiState.value.transactions
                    .single()

            assertEquals(TransactionType.TRANSFER, saved.type)
            assertEquals(destination.id, saved.destinationAccountId)
            assertEquals(Money(10_000L, "TRY"), saved.amount)
            assertNull(saved.categoryId)
            assertNull(viewModel.uiState.value.form)
        }

    @Test
    fun `changing transaction type clears category`() =
        runTest {
            seedData()
            advanceUntilIdle()

            prepareExpenseForm()

            viewModel.onFormEvent(
                TransactionFormEvent.TypeChanged(
                    TransactionType.TRANSFER,
                ),
            )

            val form = requireNotNull(viewModel.uiState.value.form)

            assertEquals(TransactionType.TRANSFER, form.type)
            assertNull(form.categoryId)
            assertNull(form.destinationAccountId)
        }

    @Test
    fun `deletion request exposes selected transaction`() =
        runTest {
            advanceUntilIdle()

            viewModel.requestDeletion(expense)

            assertEquals(
                expense,
                viewModel.uiState.value.pendingDeletion,
            )
        }

    @Test
    fun `cancel deletion preserves transaction`() =
        runTest {
            transactionRepository.saveTransaction(expense)
            advanceUntilIdle()

            viewModel.requestDeletion(expense)
            viewModel.cancelDeletion()

            assertNull(viewModel.uiState.value.pendingDeletion)
            assertEquals(
                listOf(expense),
                viewModel.uiState.value.transactions,
            )
        }

    @Test
    fun `confirmed deletion removes transaction and closes edit form`() =
        runTest {
            seedData()
            transactionRepository.saveTransaction(expense)
            advanceUntilIdle()

            viewModel.openEditForm(expense)
            viewModel.requestDeletion(expense)
            viewModel.confirmDeletion()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(state.transactions.isEmpty())
            assertNull(state.pendingDeletion)
            assertNull(state.form)
            assertFalse(state.isDeleting)
        }

    @Test
    fun `deletion failure preserves transaction and confirmation`() =
        runTest {
            transactionRepository.saveTransaction(expense)
            advanceUntilIdle()

            transactionRepository.shouldFailWrites = true

            viewModel.requestDeletion(expense)
            viewModel.confirmDeletion()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(state.hasError)
            assertFalse(state.isDeleting)
            assertEquals(expense, state.pendingDeletion)
            assertEquals(listOf(expense), state.transactions)
        }

    @Test
    fun `filter updates visible transactions`() =
        runTest {
            transactionRepository.saveTransaction(expense)
            advanceUntilIdle()

            viewModel.updateFilter(
                TransactionFilter(type = TransactionType.INCOME),
            )

            assertTrue(
                viewModel.uiState.value.visibleTransactions
                    .isEmpty(),
            )
            assertTrue(viewModel.uiState.value.filter.isActive)
        }

    @Test
    fun `clearing filters restores visible transactions`() =
        runTest {
            transactionRepository.saveTransaction(expense)
            advanceUntilIdle()

            viewModel.updateFilter(
                TransactionFilter(type = TransactionType.INCOME),
            )
            viewModel.clearFilters()

            assertFalse(viewModel.uiState.value.filter.isActive)
            assertEquals(
                listOf(expense),
                viewModel.uiState.value.visibleTransactions,
            )
        }

    @Test
    fun `dismissing error clears error state`() =
        runTest {
            seedData()
            advanceUntilIdle()

            prepareExpenseForm()
            transactionRepository.shouldFailWrites = true

            viewModel.saveTransaction()
            advanceUntilIdle()

            viewModel.dismissError()

            assertFalse(viewModel.uiState.value.hasError)
        }

    private suspend fun seedData() {
        accountRepository.saveAccount(account)
        accountRepository.saveAccount(destination)
        categoryRepository.saveCategory(category)
    }

    private fun prepareExpenseForm() {
        viewModel.openCreateForm(TransactionType.EXPENSE)

        viewModel.onFormEvent(
            TransactionFormEvent.AmountChanged("250"),
        )
        viewModel.onFormEvent(
            TransactionFormEvent.CategoryChanged(category.id),
        )
    }
}
