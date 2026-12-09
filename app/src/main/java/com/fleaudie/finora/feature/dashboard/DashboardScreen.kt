package com.fleaudie.finora.feature.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.DashboardData
import com.fleaudie.finora.core.model.DashboardSummary
import com.fleaudie.finora.feature.dashboard.components.DashboardAccountCard
import com.fleaudie.finora.feature.dashboard.components.DashboardBalanceCard
import com.fleaudie.finora.feature.dashboard.components.DashboardBudgetSection
import com.fleaudie.finora.feature.dashboard.components.DashboardMonthlyCard
import com.fleaudie.finora.feature.dashboard.components.DashboardSectionHeader
import com.fleaudie.finora.feature.dashboard.components.DashboardTransactionCard
import com.fleaudie.finora.ui.theme.FinoraTheme
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun DashboardScreen(
    onViewAccounts: () -> Unit,
    onViewTransactions: () -> Unit,
    onViewBudgets: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(
                    horizontal = FinoraTheme.spacing.ScreenPadding,
                ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        DashboardHeader()

        when (val currentState = state) {
            DashboardUiState.Loading -> DashboardLoading()

            DashboardUiState.Error ->
                DashboardError(onRetry = viewModel::retry)

            is DashboardUiState.Empty ->
                DashboardEmptyContent(
                    data = currentState.data,
                    onViewAccounts = onViewAccounts,
                    onViewBudgets = onViewBudgets,
                    modifier = Modifier.weight(1f),
                )

            is DashboardUiState.Content ->
                DashboardContent(
                    data = currentState.data,
                    onViewAccounts = onViewAccounts,
                    onViewTransactions = onViewTransactions,
                    onViewBudgets = onViewBudgets,
                    modifier = Modifier.weight(1f),
                )
        }
    }
}

@Composable
private fun DashboardHeader() {
    Column(
        modifier = Modifier.padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.dashboard_title),
            style = MaterialTheme.typography.headlineLarge,
        )

        Text(
            text = stringResource(R.string.dashboard_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DashboardContent(
    data: DashboardData,
    onViewAccounts: () -> Unit,
    onViewTransactions: () -> Unit,
    onViewBudgets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            DashboardBalanceCard(summary = data.summary)
        }

        monthlyOverviewSection(data = data)

        item(key = "monthly-budgets") {
            DashboardBudgetSection(
                period = data.period,
                onViewBudgets = onViewBudgets,
            )
        }

        accountsSection(
            summary = data.summary,
            onViewAccounts = onViewAccounts,
        )

        recentTransactionsSection(
            data = data,
            onViewTransactions = onViewTransactions,
        )
    }
}

private fun LazyListScope.accountsSection(
    summary: DashboardSummary,
    onViewAccounts: () -> Unit,
) {
    val activeAccounts =
        summary.accountBalances.filterNot { it.account.isArchived }

    item {
        DashboardSectionHeader(
            title = stringResource(R.string.dashboard_my_accounts),
            onViewAll = onViewAccounts,
        )
    }

    if (activeAccounts.isEmpty()) {
        item {
            Text(
                text = stringResource(R.string.dashboard_no_active_accounts),
            )
        }
    }

    items(
        items = activeAccounts,
        key = { "account-${it.account.id}" },
    ) { balance ->
        DashboardAccountCard(balance = balance)
    }
}

private fun LazyListScope.recentTransactionsSection(
    data: DashboardData,
    onViewTransactions: () -> Unit,
) {
    item {
        DashboardSectionHeader(
            title = stringResource(R.string.dashboard_recent_transactions),
            onViewAll = onViewTransactions,
        )
    }

    if (data.summary.recentTransactions.isEmpty()) {
        item {
            Text(
                text = stringResource(R.string.transaction_empty_title),
            )
        }
    }

    items(
        items = data.summary.recentTransactions,
        key = { "transaction-${it.id}" },
    ) { transaction ->
        DashboardTransactionCard(
            transaction = transaction,
            accountBalances = data.summary.accountBalances,
            zoneId = data.period.zoneId,
        )
    }
}

private fun LazyListScope.monthlyOverviewSection(data: DashboardData) {
    val monthLabel =
        data.period.yearMonth.format(
            DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault()),
        )

    item {
        Text(
            text = stringResource(R.string.dashboard_monthly_overview),
            style = MaterialTheme.typography.titleLarge,
        )

        Text(
            text = monthLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    items(
        items = data.summary.currencySummaries,
        key = { "currency-${it.currencyCode}" },
    ) { currencySummary ->
        DashboardMonthlyCard(summary = currencySummary)
    }
}

@Composable
private fun DashboardLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun DashboardError(onRetry: () -> Unit) {
    DashboardMessage(
        title = stringResource(R.string.dashboard_error_title),
        description = stringResource(R.string.dashboard_error_description),
        actionLabel = stringResource(R.string.action_retry),
        onAction = onRetry,
    )
}

@Composable
private fun DashboardEmpty(onViewAccounts: () -> Unit) {
    DashboardMessage(
        title = stringResource(R.string.dashboard_empty_title),
        description = stringResource(R.string.dashboard_empty_description),
        actionLabel = stringResource(R.string.dashboard_manage_accounts),
        onAction = onViewAccounts,
    )
}

@Composable
private fun DashboardEmptyContent(
    data: DashboardData,
    onViewAccounts: () -> Unit,
    onViewBudgets: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            DashboardEmpty(
                onViewAccounts = onViewAccounts,
            )
        }

        item(key = "monthly-budgets") {
            DashboardBudgetSection(
                period = data.period,
                onViewBudgets = onViewBudgets,
            )
        }
    }
}

@Composable
private fun DashboardMessage(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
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
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )

            Button(onClick = onAction) {
                Text(actionLabel)
            }
        }
    }
}
