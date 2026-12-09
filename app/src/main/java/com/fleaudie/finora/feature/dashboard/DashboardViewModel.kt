package com.fleaudie.finora.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.DashboardData
import com.fleaudie.finora.domain.usecase.ObserveDashboardUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DashboardViewModel
    internal constructor(
        private val observeDashboardUseCase: ObserveDashboardUseCase,
        private val computationDispatcher: CoroutineDispatcher,
    ) : ViewModel() {
        @Inject
        constructor(
            observeDashboardUseCase: ObserveDashboardUseCase,
        ) : this(
            observeDashboardUseCase,
            Dispatchers.Default,
        )

        private val retryTrigger = MutableStateFlow(0L)

        val uiState =
            retryTrigger
                .flatMapLatest {
                    observeDashboardUseCase()
                        .map<DashboardData, DashboardUiState> { data ->
                            data.toUiState()
                        }.onStart {
                            emit(DashboardUiState.Loading)
                        }.catch { exception ->
                            if (exception is CancellationException) {
                                throw exception
                            }

                            if (exception is Exception) {
                                emit(DashboardUiState.Error)
                            } else {
                                throw exception
                            }
                        }.flowOn(computationDispatcher)
                }.stateIn(
                    scope = viewModelScope,
                    started =
                        SharingStarted.WhileSubscribed(
                            stopTimeoutMillis = STOP_TIMEOUT_MILLIS,
                            replayExpirationMillis = 0L,
                        ),
                    initialValue = DashboardUiState.Loading,
                )

        fun retry() {
            retryTrigger.update { it + 1L }
        }

        private fun DashboardData.toUiState(): DashboardUiState =
            if (
                summary.accountBalances.isEmpty() &&
                summary.recentTransactions.isEmpty() &&
                summary.currencySummaries.isEmpty()
            ) {
                DashboardUiState.Empty(this)
            } else {
                DashboardUiState.Content(this)
            }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
