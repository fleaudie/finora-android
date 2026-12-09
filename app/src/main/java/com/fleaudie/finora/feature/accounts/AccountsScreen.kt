package com.fleaudie.finora.feature.accounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.accounts.components.AccountBalanceCard
import com.fleaudie.finora.feature.accounts.components.AccountCard
import com.fleaudie.finora.feature.accounts.components.AccountForm
import com.fleaudie.finora.feature.accounts.components.AccountsEmptyState
import com.fleaudie.finora.ui.theme.FinoraTheme

@Composable
fun AccountsScreen(
    modifier: Modifier = Modifier,
    viewModel: AccountsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    AccountsContent(
        state = uiState,
        viewModel = viewModel,
        modifier = modifier,
    )

    formState?.let { form ->
        AccountForm(
            state = form,
            isSaving = uiState.isSaving,
            viewModel = viewModel,
        )
    }
}

@Composable
private fun AccountsContent(
    state: AccountsUiState,
    viewModel: AccountsViewModel,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(
                    horizontal = FinoraTheme.spacing.ScreenPadding,
                ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AccountsHeader(
            onCreateAccount = viewModel::openCreateForm,
            enabled = !state.isLoading && !state.isSaving,
        )

        if (state.hasError) {
            AccountsError(
                onDismiss = viewModel::dismissError,
            )
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            AccountsList(
                state = state,
                viewModel = viewModel,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AccountsHeader(
    onCreateAccount: () -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.accounts_title),
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = stringResource(R.string.accounts_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FilledTonalIconButton(
            onClick = onCreateAccount,
            enabled = enabled,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription =
                    stringResource(R.string.account_create),
            )
        }
    }
}

@Composable
private fun AccountsList(
    state: AccountsUiState,
    viewModel: AccountsViewModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            AccountBalanceCard(
                accountBalances = state.accountBalances,
            )
        }

        item {
            AccountFilters(
                showArchived = state.showArchived,
                onFilterChanged = viewModel::showArchived,
            )
        }

        if (state.visibleAccounts.isEmpty()) {
            item {
                AccountsEmptyState(
                    showArchived = state.showArchived,
                    onCreateAccount = viewModel::openCreateForm,
                )
            }
        }

        items(
            items = state.visibleAccounts,
            key = { account -> account.id },
        ) { account ->
            AccountCard(
                account = account,
                currentBalance = state.currentBalanceFor(account.id),
                onClick = {
                    viewModel.openEditForm(account)
                },
            )
        }
    }
}

@Composable
private fun AccountFilters(
    showArchived: Boolean,
    onFilterChanged: (Boolean) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = !showArchived,
            onClick = { onFilterChanged(false) },
            label = {
                Text(stringResource(R.string.account_active))
            },
        )

        FilterChip(
            selected = showArchived,
            onClick = { onFilterChanged(true) },
            label = {
                Text(stringResource(R.string.account_archived))
            },
        )
    }
}

@Composable
private fun AccountsError(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.account_operation_error),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )

        TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.account_dismiss))
        }
    }
}
