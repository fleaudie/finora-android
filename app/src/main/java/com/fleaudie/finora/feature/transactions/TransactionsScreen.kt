package com.fleaudie.finora.feature.transactions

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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.transactions.components.DeleteTransactionDialog
import com.fleaudie.finora.feature.transactions.components.TransactionCard
import com.fleaudie.finora.feature.transactions.components.TransactionFilterBar
import com.fleaudie.finora.feature.transactions.components.TransactionFilterSheet
import com.fleaudie.finora.feature.transactions.components.TransactionForm
import com.fleaudie.finora.feature.transactions.components.TransactionsEmptyState
import com.fleaudie.finora.ui.theme.FinoraTheme

@Composable
fun TransactionsScreen(
    onManageCategories: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showFilters by rememberSaveable {
        mutableStateOf(false)
    }

    TransactionsContent(
        state = state,
        viewModel = viewModel,
        onManageCategories = onManageCategories,
        onOpenFilters = { showFilters = true },
        modifier = modifier,
    )

    if (showFilters) {
        TransactionFilterSheet(
            state = state,
            onApply = {
                viewModel.updateFilter(it)
                showFilters = false
            },
            onDismiss = { showFilters = false },
        )
    }

    TransactionOverlays(
        state = state,
        viewModel = viewModel,
    )
}

@Composable
private fun TransactionOverlays(
    state: TransactionsUiState,
    viewModel: TransactionsViewModel,
) {
    state.form?.let { form ->
        TransactionForm(
            state = state,
            form = form,
            viewModel = viewModel,
        )
    }

    state.pendingDeletion?.let { transaction ->
        DeleteTransactionDialog(
            transaction = transaction,
            isDeleting = state.isDeleting,
            hasError = state.hasError,
            onConfirm = viewModel::confirmDeletion,
            onDismiss = viewModel::cancelDeletion,
        )
    }
}

@Composable
private fun TransactionsContent(
    state: TransactionsUiState,
    viewModel: TransactionsViewModel,
    onManageCategories: () -> Unit,
    onOpenFilters: () -> Unit,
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
        TransactionsHeader(
            onCreateTransaction = {
                viewModel.openCreateForm()
            },
            onManageCategories = onManageCategories,
            enabled = !state.isLoading && !state.isBusy,
        )

        if (state.hasError) {
            TransactionsError(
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
            TransactionFilterBar(
                hasActiveFilters = state.filter.isActive,
                resultCount = state.visibleTransactions.size,
                onOpenFilters = onOpenFilters,
                onClearFilters = viewModel::clearFilters,
                enabled = !state.isBusy,
            )

            TransactionsList(
                state = state,
                viewModel = viewModel,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TransactionsHeader(
    onCreateTransaction: () -> Unit,
    onManageCategories: () -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.transactions_title),
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = stringResource(R.string.transactions_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        IconButton(
            onClick = onManageCategories,
            enabled = enabled,
        ) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription =
                    stringResource(R.string.categories_title),
            )
        }

        FilledTonalIconButton(
            onClick = onCreateTransaction,
            enabled = enabled,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription =
                    stringResource(R.string.add_transaction_title),
            )
        }
    }
}

@Composable
private fun TransactionsList(
    state: TransactionsUiState,
    viewModel: TransactionsViewModel,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.visibleTransactions.isEmpty()) {
            item {
                TransactionsEmptyState(
                    hasActiveFilters = state.filter.isActive,
                    onCreateTransaction = {
                        viewModel.openCreateForm()
                    },
                    onClearFilters = viewModel::clearFilters,
                )
            }
        }

        items(
            items = state.visibleTransactions,
            key = { transaction -> transaction.id },
        ) { transaction ->
            TransactionCard(
                transaction = transaction,
                accountName =
                    state.accountNameFor(transaction.accountId)
                        ?: stringResource(
                            R.string.transaction_unknown_account,
                        ),
                categoryName =
                    transaction.categoryId?.let {
                        state.categoryNameFor(it)
                    },
                destinationAccountName =
                    transaction.destinationAccountId?.let {
                        state.accountNameFor(it)
                            ?: stringResource(
                                R.string.transaction_unknown_account,
                            )
                    },
                onClick = {
                    viewModel.openEditForm(transaction)
                },
            )
        }
    }
}

@Composable
private fun TransactionsError(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.transaction_operation_error),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )

        TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.account_dismiss))
        }
    }
}
