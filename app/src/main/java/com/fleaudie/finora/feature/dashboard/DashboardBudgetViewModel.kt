package com.fleaudie.finora.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.core.model.DashboardPeriod
import com.fleaudie.finora.domain.usecase.ObserveBudgetProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
internal class DashboardBudgetViewModel
    internal constructor(
        private val observeBudgetProgressUseCase: ObserveBudgetProgressUseCase,
        private val computationDispatcher: CoroutineDispatcher,
    ) : ViewModel() {
        @Inject
        constructor(
            observeBudgetProgressUseCase: ObserveBudgetProgressUseCase,
        ) : this(
            observeBudgetProgressUseCase,
            Dispatchers.Default,
        )

        private val selectedPeriod =
            MutableStateFlow<DashboardPeriod?>(null)

        private val retryTrigger = MutableStateFlow(0L)

        val uiState =
            combine(
                selectedPeriod,
                retryTrigger,
            ) { period, _ ->
                period
            }.flatMapLatest { period ->
                if (period == null) {
                    flowOf(DashboardBudgetUiState.Loading)
                } else {
                    observeBudgetProgressUseCase(
                        month = period.yearMonth,
                        zoneId = period.zoneId,
                    ).map<List<BudgetProgress>, DashboardBudgetUiState> {
                        DashboardBudgetUiState.Content(it)
                    }.onStart {
                        emit(DashboardBudgetUiState.Loading)
                    }.catch { exception ->
                        if (exception is CancellationException) {
                            throw exception
                        }

                        if (exception is Exception) {
                            emit(DashboardBudgetUiState.Error)
                        } else {
                            throw exception
                        }
                    }.flowOn(computationDispatcher)
                }
            }.stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        stopTimeoutMillis = STOP_TIMEOUT_MILLIS,
                        replayExpirationMillis = 0L,
                    ),
                initialValue = DashboardBudgetUiState.Loading,
            )

        fun selectPeriod(period: DashboardPeriod) {
            selectedPeriod.value = period
        }

        fun retry() {
            retryTrigger.update { it + 1L }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
