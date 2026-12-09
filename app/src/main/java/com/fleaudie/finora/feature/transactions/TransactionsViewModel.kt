package com.fleaudie.finora.feature.transactions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import com.fleaudie.finora.domain.usecase.DeleteTransactionUseCase
import com.fleaudie.finora.domain.usecase.SaveTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionsViewModel
    @Inject
    constructor(
        private val transactionRepository: TransactionRepository,
        private val accountRepository: AccountRepository,
        private val categoryRepository: CategoryRepository,
        private val saveTransactionUseCase: SaveTransactionUseCase,
        private val deleteTransactionUseCase: DeleteTransactionUseCase,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(TransactionsUiState())
        val uiState = _uiState.asStateFlow()

        init {
            viewModelScope.launch {
                combine(
                    transactionRepository.observeTransactions(),
                    accountRepository.observeAccounts(),
                    categoryRepository.observeCategories(),
                ) { transactions, accounts, categories ->
                    Triple(transactions, accounts, categories)
                }.catch {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            hasError = true,
                        )
                    }
                }.collect { (transactions, accounts, categories) ->
                    _uiState.update {
                        it.copy(
                            transactions = transactions,
                            accounts = accounts,
                            categories = categories,
                            isLoading = false,
                        )
                    }
                }
            }
        }

        fun openCreateForm(type: TransactionType = TransactionType.EXPENSE) {
            val state = _uiState.value

            if (state.isBusy || state.isLoading) return

            _uiState.update {
                it.copy(
                    form =
                        TransactionFormState(
                            type = type,
                            accountId = state.activeAccounts.firstOrNull()?.id,
                        ),
                    pendingDeletion = null,
                    hasError = false,
                )
            }
        }

        fun openEditForm(transaction: Transaction) {
            if (_uiState.value.isBusy) return

            _uiState.update {
                it.copy(
                    form = transaction.toFormState(),
                    pendingDeletion = null,
                    hasError = false,
                )
            }
        }

        fun closeForm() {
            if (_uiState.value.isBusy) return

            _uiState.update {
                it.copy(form = null)
            }
        }

        fun onFormEvent(event: TransactionFormEvent) {
            if (_uiState.value.isBusy) return

            _uiState.update { state ->
                val form = state.form ?: return@update state

                state.copy(
                    form =
                        reduceFormEvent(
                            state = state,
                            form = form,
                            event = event,
                        ).copy(hasValidationError = false),
                )
            }
        }

        fun updateFilter(filter: TransactionFilter) {
            _uiState.update {
                it.copy(filter = filter)
            }
        }

        fun clearFilters() {
            updateFilter(TransactionFilter())
        }

        fun saveTransaction() {
            val state = _uiState.value

            if (state.isBusy) return

            val form = state.form ?: return

            val transaction =
                form.toTransaction(
                    accounts = state.accounts,
                    categories = state.categories,
                )

            if (transaction == null) {
                _uiState.update {
                    it.copy(
                        form = form.copy(hasValidationError = true),
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSaving = true,
                        hasError = false,
                    )
                }

                viewModelScope.launch {
                    try {
                        saveTransactionUseCase(transaction)

                        _uiState.update {
                            it.copy(form = null)
                        }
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

        fun requestDeletion(transaction: Transaction) {
            if (_uiState.value.isBusy) return

            _uiState.update {
                it.copy(pendingDeletion = transaction)
            }
        }

        fun cancelDeletion() {
            if (_uiState.value.isBusy) return

            _uiState.update {
                it.copy(pendingDeletion = null)
            }
        }

        fun confirmDeletion() {
            val state = _uiState.value

            if (state.isBusy) return

            val transaction = state.pendingDeletion ?: return

            _uiState.update {
                it.copy(
                    isDeleting = true,
                    hasError = false,
                )
            }

            viewModelScope.launch {
                try {
                    deleteTransactionUseCase(transaction.id)

                    _uiState.update {
                        it.copy(
                            pendingDeletion = null,
                            form =
                                it.form?.takeUnless { form ->
                                    form.originalTransaction?.id ==
                                        transaction.id
                                },
                        )
                    }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    _uiState.update {
                        it.copy(hasError = true)
                    }
                } finally {
                    _uiState.update {
                        it.copy(isDeleting = false)
                    }
                }
            }
        }

        fun dismissError() {
            _uiState.update {
                it.copy(hasError = false)
            }
        }
    }
