package com.fleaudie.finora.feature.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.usecase.ObserveAccountBalancesUseCase
import com.fleaudie.finora.domain.usecase.SaveAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountsViewModel
    @Inject
    constructor(
        private val repository: AccountRepository,
        private val saveAccountUseCase: SaveAccountUseCase,
        private val observeAccountBalancesUseCase: ObserveAccountBalancesUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(AccountsUiState())
        val uiState = _uiState.asStateFlow()

        private val _formState =
            MutableStateFlow<AccountFormState?>(null)

        val formState = _formState.asStateFlow()

        init {
            observeAccounts()
        }

        private fun observeAccounts() {
            viewModelScope.launch {
                observeAccountBalancesUseCase()
                    .catch {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                hasError = true,
                            )
                        }
                    }.collect { accountBalances ->
                        _uiState.update {
                            it.copy(
                                accountBalances = accountBalances,
                                isLoading = false,
                            )
                        }
                    }
            }
        }

        fun showArchived(show: Boolean) {
            _uiState.update {
                it.copy(showArchived = show)
            }
        }

        fun openCreateForm() {
            if (!_uiState.value.isSaving) {
                _formState.value = AccountFormState()
            }
        }

        fun openEditForm(account: Account) {
            if (!_uiState.value.isSaving) {
                _formState.value = account.toFormState()
            }
        }

        fun closeForm() {
            if (!_uiState.value.isSaving) {
                _formState.value = null
            }
        }

        fun onFormEvent(event: AccountFormEvent) {
            if (_uiState.value.isSaving) return

            _formState.update { state ->
                state?.let {
                    when (event) {
                        is AccountFormEvent.NameChanged ->
                            it.copy(name = event.name)

                        is AccountFormEvent.TypeChanged ->
                            it.copy(type = event.type)

                        is AccountFormEvent.CurrencyChanged ->
                            it.copy(currencyCode = event.currencyCode)

                        is AccountFormEvent.BalanceChanged ->
                            it.copy(openingBalance = event.balance)
                    }.copy(hasValidationError = false)
                }
            }
        }

        fun saveAccount() {
            if (_uiState.value.isSaving) return

            val form = _formState.value ?: return
            val account = form.toAccount()

            if (account == null) {
                _formState.update {
                    it?.copy(hasValidationError = true)
                }
            } else {
                executeWrite {
                    saveAccountUseCase(account)
                    _formState.value = null
                }
            }
        }

        fun toggleArchiveStatus(account: Account) {
            executeWrite {
                val now = System.currentTimeMillis()

                if (account.isArchived) {
                    repository.restoreAccount(account.id, now)
                } else {
                    repository.archiveAccount(account.id, now)
                }

                _formState.value = null
            }
        }

        fun dismissError() {
            _uiState.update {
                it.copy(hasError = false)
            }
        }

        private fun executeWrite(operation: suspend () -> Unit) {
            if (_uiState.value.isSaving) return

            _uiState.update {
                it.copy(
                    isSaving = true,
                    hasError = false,
                )
            }

            viewModelScope.launch {
                try {
                    operation()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    _uiState.update {
                        it.copy(hasError = true)
                    }
                } finally {
                    _uiState.update {
                        it.copy(isSaving = false)
                    }
                }
            }
        }
    }
