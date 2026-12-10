package com.fleaudie.finora.feature.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.AnalyticsData
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.domain.usecase.ObserveAnalyticsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class AnalyticsViewModel
    internal constructor(
        private val observeAnalyticsUseCase: ObserveAnalyticsUseCase,
        private val computationDispatcher: CoroutineDispatcher,
        private val clock: Clock,
        private val zoneId: ZoneId,
    ) : ViewModel() {
        @Inject
        constructor(
            observeAnalyticsUseCase: ObserveAnalyticsUseCase,
        ) : this(
            observeAnalyticsUseCase,
            Dispatchers.Default,
            Clock.systemUTC(),
            ZoneId.systemDefault(),
        )

        private val selectedPeriod =
            MutableStateFlow(currentMonthPeriod())

        private val selectedCurrency =
            MutableStateFlow<String?>(null)

        private val retryTrigger = MutableStateFlow(0L)

        private val analyticsState =
            combine(
                selectedPeriod,
                retryTrigger,
            ) { period, _ ->
                period
            }.flatMapLatest { period ->
                observeAnalyticsUseCase(period)
                    .map<AnalyticsData, AnalyticsUiState> { data ->
                        data.toUiState()
                    }.onStart {
                        emit(AnalyticsUiState.Loading(period))
                    }.catch { exception ->
                        if (exception is CancellationException) {
                            throw exception
                        }

                        if (exception is Exception) {
                            emit(AnalyticsUiState.Error(period))
                        } else {
                            throw exception
                        }
                    }.flowOn(computationDispatcher)
            }

        val uiState: StateFlow<AnalyticsUiState> =
            combine(
                analyticsState,
                selectedCurrency,
            ) { state, currency ->
                if (
                    state is AnalyticsUiState.Content &&
                    currency != null &&
                    currency in state.availableCurrencies
                ) {
                    state.copy(
                        selectedCurrencyCode = currency,
                    )
                } else {
                    state
                }
            }.stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        stopTimeoutMillis = STOP_TIMEOUT_MILLIS,
                        replayExpirationMillis = 0L,
                    ),
                initialValue =
                    AnalyticsUiState.Loading(
                        selectedPeriod.value,
                    ),
            )

        fun onAction(action: AnalyticsAction) {
            when (action) {
                AnalyticsAction.Retry ->
                    retryTrigger.update { it + 1L }

                is AnalyticsAction.SelectCurrency ->
                    selectCurrency(action.currencyCode)

                is AnalyticsAction.SelectMonth ->
                    selectMonth(action.month)

                is AnalyticsAction.SelectDateRange ->
                    selectDateRange(
                        startDate = action.startDate,
                        endDateInclusive = action.endDateInclusive,
                    )

                AnalyticsAction.PreviousMonth ->
                    moveMonth(-1L)

                AnalyticsAction.NextMonth ->
                    moveMonth(1L)

                AnalyticsAction.ResetPeriod ->
                    selectedPeriod.value = currentMonthPeriod()
            }
        }

        private fun selectCurrency(currencyCode: String) {
            val state = uiState.value

            if (
                state is AnalyticsUiState.Content &&
                currencyCode in state.availableCurrencies
            ) {
                selectedCurrency.value = currencyCode
            }
        }

        private fun selectMonth(month: YearMonth) {
            selectedPeriod.value =
                AnalyticsPeriod.forMonth(
                    yearMonth = month,
                    zoneId = zoneId,
                )
        }

        private fun selectDateRange(
            startDate: LocalDate,
            endDateInclusive: LocalDate,
        ) {
            if (endDateInclusive.isBefore(startDate)) {
                return
            }

            selectedPeriod.value =
                AnalyticsPeriod(
                    startDate = startDate,
                    endDateInclusive = endDateInclusive,
                    zoneId = zoneId,
                )
        }

        private fun moveMonth(monthOffset: Long) {
            val currentMonth =
                YearMonth.from(
                    selectedPeriod.value.endDateInclusive,
                )

            selectMonth(
                currentMonth.plusMonths(monthOffset),
            )
        }

        private fun currentMonthPeriod(): AnalyticsPeriod =
            AnalyticsPeriod.forMonth(
                yearMonth =
                    YearMonth.now(
                        clock.withZone(zoneId),
                    ),
                zoneId = zoneId,
            )

        private fun AnalyticsData.toUiState(): AnalyticsUiState {
            val firstCurrency =
                currencyAnalytics.firstOrNull()?.currencyCode

            return if (firstCurrency == null) {
                AnalyticsUiState.Empty(period)
            } else {
                AnalyticsUiState.Content(
                    data = this,
                    selectedCurrencyCode = firstCurrency,
                )
            }
        }

        private companion object {
            const val STOP_TIMEOUT_MILLIS = 5_000L
        }
    }
