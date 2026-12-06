package com.fleaudie.finora.feature.accounts

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.domain.usecase.SaveAccountUseCase
import com.fleaudie.finora.testing.FakeAccountRepository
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
class AccountsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeAccountRepository
    private lateinit var viewModel: AccountsViewModel

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100000L, "TRY"),
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    @Before
    fun setUp() {
        repository = FakeAccountRepository()

        viewModel =
            AccountsViewModel(
                repository = repository,
                saveAccountUseCase =
                    SaveAccountUseCase(repository),
            )
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
    }

    @Test
    fun `initial state loads accounts`() =
        runTest {
            repository.saveAccount(account)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(listOf(account), state.accounts)
        }

    @Test
    fun `create form opens with default values`() =
        runTest {
            viewModel.openCreateForm()

            val form = viewModel.formState.value

            assertNotNull(form)
            assertEquals("", form?.name)
            assertEquals("TRY", form?.currencyCode)
            assertEquals("0", form?.openingBalance)
        }

    @Test
    fun `form events update form state`() =
        runTest {
            viewModel.openCreateForm()

            viewModel.onFormEvent(
                AccountFormEvent.NameChanged("Savings"),
            )
            viewModel.onFormEvent(
                AccountFormEvent.TypeChanged(AccountType.SAVINGS),
            )
            viewModel.onFormEvent(
                AccountFormEvent.CurrencyChanged("USD"),
            )
            viewModel.onFormEvent(
                AccountFormEvent.BalanceChanged("125.50"),
            )

            val form = viewModel.formState.value

            assertEquals("Savings", form?.name)
            assertEquals(AccountType.SAVINGS, form?.type)
            assertEquals("USD", form?.currencyCode)
            assertEquals("125.50", form?.openingBalance)
        }

    @Test
    fun `valid account is saved and form closes`() =
        runTest {
            viewModel.openCreateForm()

            viewModel.onFormEvent(
                AccountFormEvent.NameChanged("Cash"),
            )
            viewModel.onFormEvent(
                AccountFormEvent.BalanceChanged("250.50"),
            )

            viewModel.saveAccount()

            advanceUntilIdle()

            val savedAccount =
                viewModel.uiState.value.accounts
                    .single()

            assertEquals("Cash", savedAccount.name)
            assertEquals(
                Money(25050L, "TRY"),
                savedAccount.openingBalance,
            )
            assertNull(viewModel.formState.value)
            assertFalse(viewModel.uiState.value.isSaving)
        }

    @Test
    fun `invalid account is not saved`() =
        runTest {
            viewModel.openCreateForm()
            viewModel.saveAccount()

            advanceUntilIdle()

            assertTrue(
                viewModel.formState.value?.hasValidationError == true,
            )
            assertTrue(
                viewModel.uiState.value.accounts
                    .isEmpty(),
            )
        }

    @Test
    fun `editing account preserves identity`() =
        runTest {
            repository.saveAccount(account)

            advanceUntilIdle()

            viewModel.openEditForm(account)
            viewModel.onFormEvent(
                AccountFormEvent.NameChanged("Updated Account"),
            )

            viewModel.saveAccount()

            advanceUntilIdle()

            val updatedAccount =
                viewModel.uiState.value.accounts
                    .single()

            assertEquals(account.id, updatedAccount.id)
            assertEquals(account.createdAt, updatedAccount.createdAt)
            assertEquals("Updated Account", updatedAccount.name)
        }

    @Test
    fun `archiving account removes it from active list`() =
        runTest {
            repository.saveAccount(account)

            advanceUntilIdle()

            viewModel.toggleArchiveStatus(account)

            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value.activeAccounts
                    .isEmpty(),
            )

            viewModel.showArchived(true)

            assertTrue(
                viewModel.uiState.value.visibleAccounts
                    .single()
                    .isArchived,
            )
        }

    @Test
    fun `restoring account returns it to active list`() =
        runTest {
            val archivedAccount =
                account.copy(isArchived = true)

            repository.saveAccount(archivedAccount)

            advanceUntilIdle()

            viewModel.toggleArchiveStatus(archivedAccount)

            advanceUntilIdle()

            assertFalse(
                viewModel.uiState.value.activeAccounts
                    .single()
                    .isArchived,
            )
        }

    @Test
    fun `repository failure exposes error and preserves form`() =
        runTest {
            repository.shouldFailWrites = true

            viewModel.openCreateForm()
            viewModel.onFormEvent(
                AccountFormEvent.NameChanged("Cash"),
            )

            viewModel.saveAccount()

            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.hasError)
            assertFalse(viewModel.uiState.value.isSaving)
            assertNotNull(viewModel.formState.value)
            assertTrue(
                viewModel.uiState.value.accounts
                    .isEmpty(),
            )
        }
}
