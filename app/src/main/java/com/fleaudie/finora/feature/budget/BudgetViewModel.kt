package com.fleaudie.finora.feature.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.usecase.DeleteBudgetUseCase
import com.fleaudie.finora.domain.usecase.ObserveBudgetProgressUseCase
import com.fleaudie.finora.domain.usecase.SaveBudgetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BudgetViewModel
    internal constructor(
        private val observeBudgetProgressUseCase: ObserveBudgetProgressUseCase,
        private val saveBudgetUseCase: SaveBudgetUseCase,
        private val deleteBudgetUseCase: DeleteBudgetUseCase,
        private val categoryRepository: CategoryRepository,
        private val accountRepository: AccountRepository,
        private val computationDispatcher: CoroutineDispatcher,
        private val zoneId: ZoneId,
    ) : ViewModel() {
        @Inject
        constructor(
            observeBudgetProgressUseCase: ObserveBudgetProgressUseCase,
            saveBudgetUseCase: SaveBudgetUseCase,
            deleteBudgetUseCase: DeleteBudgetUseCase,
            categoryRepository: CategoryRepository,
            accountRepository: AccountRepository,
        ) : this(
            observeBudgetProgressUseCase = observeBudgetProgressUseCase,
            saveBudgetUseCase = saveBudgetUseCase,
            deleteBudgetUseCase = deleteBudgetUseCase,
            categoryRepository = categoryRepository,
            accountRepository = accountRepository,
            computationDispatcher = Dispatchers.Default,
            zoneId = ZoneId.systemDefault(),
        )

        private val _uiState =
            MutableStateFlow(
                BudgetUiState(
                    selectedMonth = YearMonth.now(zoneId),
                ),
            )

        val uiState = _uiState.asStateFlow()

        private val selectedMonth =
            MutableStateFlow(YearMonth.now(zoneId))

        private val retryTrigger = MutableStateFlow(0L)

        init {
            observeBudgets()
        }

        fun onAction(action: BudgetUiAction) {
            when (action) {
                BudgetUiAction.PreviousMonth ->
                    selectMonth(selectedMonth.value.minusMonths(1))

                BudgetUiAction.NextMonth ->
                    selectMonth(selectedMonth.value.plusMonths(1))

                BudgetUiAction.CurrentMonth ->
                    selectMonth(YearMonth.now(zoneId))

                is BudgetUiAction.SelectMonth ->
                    selectMonth(action.month)

                BudgetUiAction.SaveBudget ->
                    saveBudget()

                BudgetUiAction.ConfirmDeletion ->
                    confirmDeletion()

                BudgetUiAction.Retry ->
                    retry()

                else ->
                    _uiState.update {
                        BudgetStateReducer.reduce(it, action)
                    }
            }
        }

        private fun observeBudgets() {
            viewModelScope.launch {
                combine(
                    selectedMonth,
                    retryTrigger,
                ) { month, _ ->
                    month
                }.flatMapLatest { month ->
                    observeMonth(month)
                        .map<BudgetContent, BudgetLoadResult> {
                            BudgetLoadResult.Content(it)
                        }.catch { exception ->
                            if (exception is CancellationException) {
                                throw exception
                            }

                            if (exception is Exception) {
                                emit(BudgetLoadResult.Error(month))
                            } else {
                                throw exception
                            }
                        }.flowOn(computationDispatcher)
                }.collect { result ->
                    handleLoadResult(result)
                }
            }
        }

        private fun observeMonth(month: YearMonth) =
            combine(
                observeBudgetProgressUseCase(
                    month = month,
                    zoneId = zoneId,
                ),
                categoryRepository.observeCategories(),
                accountRepository.observeAccounts(),
            ) { budgets, categories, accounts ->
                BudgetContent(
                    month = month,
                    budgets = budgets,
                    categories = categories,
                    currencyCodes =
                        (
                            accounts.map {
                                it.openingBalance.currencyCode
                            } +
                                budgets.map {
                                    it.budget.amount.currencyCode
                                }
                        ).distinct().sorted(),
                )
            }

        private fun handleLoadResult(result: BudgetLoadResult) {
            _uiState.update { state ->
                when (result) {
                    is BudgetLoadResult.Content -> {
                        val content = result.data

                        if (content.month != state.selectedMonth) {
                            state
                        } else {
                            state.copy(
                                budgets = content.budgets,
                                categories = content.categories,
                                currencyCodes = content.currencyCodes,
                                isLoading = false,
                                hasLoadError = false,
                            )
                        }
                    }

                    is BudgetLoadResult.Error -> {
                        if (result.month != state.selectedMonth) {
                            state
                        } else {
                            state.copy(
                                isLoading = false,
                                hasLoadError = true,
                            )
                        }
                    }
                }
            }
        }

        private fun selectMonth(month: YearMonth) {
            val state = _uiState.value

            if (!state.canChangeMonth || month == state.selectedMonth) {
                return
            }

            _uiState.update {
                it.copy(
                    selectedMonth = month,
                    budgets = emptyList(),
                    isLoading = true,
                    hasLoadError = false,
                    hasOperationError = false,
                )
            }

            selectedMonth.value = month
        }

        private fun saveBudget() {
            val state = _uiState.value
            val form = state.form

            if (!state.canPerformOperation || form == null) {
                return
            }

            val budget = form.toBudget(state.categories)

            if (budget == null || state.hasConflictingBudget(budget)) {
                _uiState.update {
                    it.copy(
                        form = form.copy(hasValidationError = true),
                    )
                }
            } else {
                persistBudget(budget)
            }
        }

        private fun persistBudget(budget: Budget) {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    hasOperationError = false,
                )
            }

            viewModelScope.launch {
                try {
                    saveBudgetUseCase(budget)

                    _uiState.update {
                        it.copy(form = null)
                    }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    _uiState.update {
                        it.copy(hasOperationError = true)
                    }
                } finally {
                    _uiState.update {
                        it.copy(isSaving = false)
                    }
                }
            }
        }

        private fun confirmDeletion() {
            val state = _uiState.value

            if (state.isBusy) return

            val budget = state.pendingDeletion ?: return

            _uiState.update {
                it.copy(
                    isDeleting = true,
                    hasOperationError = false,
                )
            }

            viewModelScope.launch {
                try {
                    deleteBudgetUseCase(budget.id)

                    _uiState.update {
                        it.copy(pendingDeletion = null)
                    }
                } catch (exception: CancellationException) {
                    throw exception
                } catch (_: Exception) {
                    _uiState.update {
                        it.copy(hasOperationError = true)
                    }
                } finally {
                    _uiState.update {
                        it.copy(isDeleting = false)
                    }
                }
            }
        }

        private fun retry() {
            if (_uiState.value.isBusy) return

            _uiState.update {
                it.copy(
                    isLoading = true,
                    hasLoadError = false,
                )
            }

            retryTrigger.update { it + 1L }
        }

        private data class BudgetContent(
            val month: YearMonth,
            val budgets: List<BudgetProgress>,
            val categories: List<Category>,
            val currencyCodes: List<String>,
        )

        private sealed interface BudgetLoadResult {
            data class Content(
                val data: BudgetContent,
            ) : BudgetLoadResult

            data class Error(
                val month: YearMonth,
            ) : BudgetLoadResult
        }
    }
