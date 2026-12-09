package com.fleaudie.finora.feature.dashboard.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.DashboardPeriod
import com.fleaudie.finora.feature.dashboard.DashboardBudgetUiState
import com.fleaudie.finora.feature.dashboard.DashboardBudgetViewModel

@Composable
internal fun DashboardBudgetSection(
    period: DashboardPeriod,
    onViewBudgets: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardBudgetViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(period) {
        viewModel.selectPeriod(period)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DashboardSectionHeader(
            title = stringResource(R.string.dashboard_monthly_budgets),
            onViewAll = onViewBudgets,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (val currentState = state) {
                    DashboardBudgetUiState.Loading ->
                        CircularProgressIndicator()

                    DashboardBudgetUiState.Error ->
                        DashboardBudgetError(
                            onRetry = viewModel::retry,
                        )

                    is DashboardBudgetUiState.Content ->
                        DashboardBudgetSummary(
                            state = currentState,
                            onViewBudgets = onViewBudgets,
                        )
                }
            }
        }
    }
}

@Composable
private fun DashboardBudgetError(onRetry: () -> Unit) {
    Text(
        text = stringResource(R.string.budget_load_error),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodyMedium,
    )

    TextButton(onClick = onRetry) {
        Text(stringResource(R.string.budget_retry))
    }
}

@Composable
private fun DashboardBudgetSummary(
    state: DashboardBudgetUiState.Content,
    onViewBudgets: () -> Unit,
) {
    if (state.totalCount == 0) {
        Text(
            text = stringResource(R.string.budget_empty),
            style = MaterialTheme.typography.bodyMedium,
        )

        TextButton(onClick = onViewBudgets) {
            Text(stringResource(R.string.budget_create))
        }
    } else {
        Text(
            text =
                stringResource(
                    R.string.dashboard_budget_count,
                    state.totalCount,
                ),
            style = MaterialTheme.typography.titleMedium,
        )

        DashboardBudgetStatusRows(state)
    }
}

@Composable
private fun DashboardBudgetStatusRows(state: DashboardBudgetUiState.Content) {
    BudgetStatusRow(
        label = stringResource(R.string.budget_status_normal),
        count = state.normalCount,
        color = MaterialTheme.colorScheme.primary,
    )

    BudgetStatusRow(
        label = stringResource(R.string.budget_status_warning),
        count = state.warningCount,
        color = MaterialTheme.colorScheme.tertiary,
    )

    BudgetStatusRow(
        label = stringResource(R.string.budget_status_limit_reached),
        count = state.limitReachedCount,
        color = MaterialTheme.colorScheme.error,
    )

    BudgetStatusRow(
        label = stringResource(R.string.budget_status_exceeded),
        count = state.exceededCount,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
private fun BudgetStatusRow(
    label: String,
    count: Int,
    color: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.bodyMedium,
        )

        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleSmall,
        )
    }
}
