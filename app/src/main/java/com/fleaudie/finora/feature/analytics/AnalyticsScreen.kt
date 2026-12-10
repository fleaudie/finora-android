package com.fleaudie.finora.feature.analytics

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.feature.analytics.components.AnalyticsBreakdownCard
import com.fleaudie.finora.feature.analytics.components.AnalyticsComparisonCard
import com.fleaudie.finora.feature.analytics.components.AnalyticsDateFilters
import com.fleaudie.finora.feature.analytics.components.AnalyticsDateRangeDialog
import com.fleaudie.finora.feature.analytics.components.AnalyticsExportButton
import com.fleaudie.finora.feature.analytics.components.AnalyticsMonthlyTrendsCard
import com.fleaudie.finora.feature.analytics.components.AnalyticsSummaryCard
import com.fleaudie.finora.ui.theme.FinoraTheme
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun AnalyticsScreen(
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(
                    horizontal = FinoraTheme.spacing.ScreenPadding,
                ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AnalyticsHeader()

        AnalyticsPeriodSelector(
            period = state.period,
            onAction = viewModel::onAction,
        )

        when (val currentState = state) {
            is AnalyticsUiState.Loading ->
                AnalyticsLoading(
                    modifier = Modifier.weight(1f),
                )

            is AnalyticsUiState.Empty ->
                AnalyticsMessage(
                    title =
                        stringResource(
                            R.string.analytics_empty_title,
                        ),
                    description =
                        stringResource(
                            R.string.analytics_empty_description,
                        ),
                    modifier = Modifier.weight(1f),
                )

            is AnalyticsUiState.Error ->
                AnalyticsMessage(
                    title =
                        stringResource(
                            R.string.analytics_error_title,
                        ),
                    description =
                        stringResource(
                            R.string.analytics_error_description,
                        ),
                    modifier = Modifier.weight(1f),
                    onRetry = {
                        viewModel.onAction(AnalyticsAction.Retry)
                    },
                )

            is AnalyticsUiState.Content ->
                AnalyticsContent(
                    state = currentState,
                    onAction = viewModel::onAction,
                    modifier = Modifier.weight(1f),
                )
        }
    }
}

@Composable
private fun AnalyticsHeader() {
    Column(
        modifier = Modifier.padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.analytics_title),
            style = MaterialTheme.typography.headlineLarge,
        )

        Text(
            text = stringResource(R.string.analytics_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun AnalyticsPeriodSelector(
    period: AnalyticsPeriod,
    onAction: (AnalyticsAction) -> Unit,
) {
    var showDateRangeDialog by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AnalyticsPeriodNavigation(
            periodLabel = analyticsPeriodLabel(period),
            onAction = onAction,
        )

        AnalyticsDateFilters(
            period = period,
            onSelectPeriod = { selectedPeriod ->
                onAction(
                    AnalyticsAction.SelectDateRange(
                        startDate = selectedPeriod.startDate,
                        endDateInclusive =
                            selectedPeriod.endDateInclusive,
                    ),
                )
            },
        )

        TextButton(
            onClick = {
                showDateRangeDialog = true
            },
        ) {
            Text(
                stringResource(
                    R.string.analytics_select_date_range,
                ),
            )
        }
    }

    if (showDateRangeDialog) {
        AnalyticsDateRangeDialog(
            period = period,
            onDismiss = {
                showDateRangeDialog = false
            },
            onConfirm = { startDate, endDate ->
                onAction(
                    AnalyticsAction.SelectDateRange(
                        startDate = startDate,
                        endDateInclusive = endDate,
                    ),
                )

                showDateRangeDialog = false
            },
        )
    }
}

@Composable
private fun analyticsPeriodLabel(period: AnalyticsPeriod): String {
    val locale = LocalConfiguration.current.locales[0]
    val month = YearMonth.from(period.startDate)

    val isFullMonth =
        period.startDate == month.atDay(1) &&
            period.endDateInclusive == month.atEndOfMonth()

    val dateFormatter =
        DateTimeFormatter
            .ofLocalizedDate(FormatStyle.MEDIUM)
            .withLocale(locale)

    return if (isFullMonth) {
        month.format(
            DateTimeFormatter.ofPattern(
                "LLLL yyyy",
                locale,
            ),
        )
    } else {
        stringResource(
            R.string.analytics_date_range,
            period.startDate.format(dateFormatter),
            period.endDateInclusive.format(dateFormatter),
        )
    }
}

@Composable
private fun AnalyticsPeriodNavigation(
    periodLabel: String,
    onAction: (AnalyticsAction) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = {
                onAction(AnalyticsAction.PreviousMonth)
            },
        ) {
            Text(
                stringResource(
                    R.string.analytics_previous_month,
                ),
            )
        }

        Text(
            text = periodLabel,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
            textAlign =
                androidx.compose.ui.text.style.TextAlign.Center,
        )

        TextButton(
            onClick = {
                onAction(AnalyticsAction.NextMonth)
            },
        ) {
            Text(
                stringResource(
                    R.string.analytics_next_month,
                ),
            )
        }
    }
}

@Composable
private fun AnalyticsContent(
    state: AnalyticsUiState.Content,
    onAction: (AnalyticsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val analytics = state.selectedAnalytics

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "currencies") {
            AnalyticsCurrencySelector(
                currencies = state.availableCurrencies,
                selectedCurrency = state.selectedCurrencyCode,
                onSelect = {
                    onAction(
                        AnalyticsAction.SelectCurrency(it),
                    )
                },
            )
        }

        item(key = "summary") {
            AnalyticsSummaryCard(
                summary = analytics.summary,
            )
        }

        item(key = "export") {
            AnalyticsExportButton(
                period = state.period,
                analytics = analytics,
            )
        }

        item(key = "expense-breakdown") {
            AnalyticsBreakdownCard(
                title =
                    stringResource(
                        R.string.analytics_expense_breakdown,
                    ),
                items = analytics.expenseBreakdown,
            )
        }

        item(key = "income-breakdown") {
            AnalyticsBreakdownCard(
                title =
                    stringResource(
                        R.string.analytics_income_breakdown,
                    ),
                items = analytics.incomeBreakdown,
            )
        }

        item(key = "monthly-trends") {
            AnalyticsMonthlyTrendsCard(
                trends = analytics.monthlyTrends,
            )
        }

        item(key = "period-comparison") {
            AnalyticsComparisonCard(
                comparison = analytics.periodComparison,
            )
        }
    }
}

@Composable
private fun AnalyticsCurrencySelector(
    currencies: List<String>,
    selectedCurrency: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        currencies.forEach { currency ->
            FilterChip(
                selected = currency == selectedCurrency,
                onClick = { onSelect(currency) },
                label = { Text(currency) },
            )
        }
    }
}

@Composable
private fun AnalyticsLoading(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun AnalyticsMessage(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign =
                    androidx.compose.ui.text.style.TextAlign.Center,
            )

            if (onRetry != null) {
                Button(onClick = onRetry) {
                    Text(
                        stringResource(R.string.action_retry),
                    )
                }
            }
        }
    }
}
