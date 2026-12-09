package com.fleaudie.finora.feature.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.fleaudie.finora.feature.budget.components.BudgetCard
import com.fleaudie.finora.feature.budget.components.BudgetFormDialog
import com.fleaudie.finora.feature.budget.components.BudgetMonthSelector
import com.fleaudie.finora.feature.budget.components.DeleteBudgetDialog
import com.fleaudie.finora.ui.theme.FinoraTheme

@Composable
fun BudgetScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BudgetViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BudgetContent(
        state = state,
        onAction = viewModel::onAction,
        onBack = onBack,
        modifier = modifier,
    )

    BudgetOverlays(
        state = state,
        onAction = viewModel::onAction,
    )
}

@Composable
internal fun BudgetContent(
    state: BudgetUiState,
    onAction: (BudgetUiAction) -> Unit,
    onBack: () -> Unit,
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
        BudgetHeader(
            state = state,
            onAction = onAction,
            onBack = onBack,
        )

        BudgetMonthSelector(
            month = state.selectedMonth,
            enabled =
                !state.isBusy &&
                    state.form == null &&
                    state.pendingDeletion == null,
            onAction = onAction,
        )

        when {
            state.isLoading ->
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }

            state.hasLoadError ->
                BudgetMessage(
                    message = stringResource(R.string.budget_load_error),
                    buttonLabel = stringResource(R.string.budget_retry),
                    onClick = { onAction(BudgetUiAction.Retry) },
                    modifier = Modifier.weight(1f),
                )

            state.isEmpty ->
                BudgetMessage(
                    message = stringResource(R.string.budget_empty),
                    buttonLabel = stringResource(R.string.budget_create),
                    onClick = { onAction(BudgetUiAction.OpenCreateForm) },
                    modifier = Modifier.weight(1f),
                )

            else ->
                BudgetList(
                    state = state,
                    onAction = onAction,
                    modifier = Modifier.weight(1f),
                )
        }
    }
}

@Composable
private fun BudgetHeader(
    state: BudgetUiState,
    onAction: (BudgetUiAction) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.padding(top = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onBack,
                enabled = !state.isBusy,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription =
                        stringResource(R.string.budget_back),
                )
            }

            Text(
                text = stringResource(R.string.budget_title),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.weight(1f),
            )

            TextButton(
                onClick = {
                    onAction(BudgetUiAction.OpenCreateForm)
                },
                enabled = state.canOpenOverlay,
            ) {
                Text(stringResource(R.string.budget_add))
            }
        }

        Text(
            text = stringResource(R.string.budget_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BudgetList(
    state: BudgetUiState,
    onAction: (BudgetUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = state.budgets,
            key = { it.budget.id },
        ) { progress ->
            BudgetCard(
                progress = progress,
                categoryName =
                    state.categoryNameFor(progress.budget.categoryId)
                        ?: stringResource(R.string.budget_unknown_category),
                canEdit =
                    !state.isBusy &&
                        state.availableCategories.any {
                            it.id == progress.budget.categoryId
                        },
                canDelete = !state.isBusy,
                onEdit = {
                    onAction(
                        BudgetUiAction.OpenEditForm(progress.budget),
                    )
                },
                onDelete = {
                    onAction(
                        BudgetUiAction.RequestDeletion(progress.budget),
                    )
                },
            )
        }
    }
}

@Composable
private fun BudgetMessage(
    message: String,
    buttonLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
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
                text = message,
                style = MaterialTheme.typography.bodyLarge,
            )

            Button(onClick = onClick) {
                Text(buttonLabel)
            }
        }
    }
}

@Composable
private fun BudgetOverlays(
    state: BudgetUiState,
    onAction: (BudgetUiAction) -> Unit,
) {
    state.form?.let { form ->
        BudgetFormDialog(
            state = state,
            form = form,
            onAction = onAction,
        )
    }

    state.pendingDeletion?.let { budget ->
        DeleteBudgetDialog(
            categoryName =
                state.categoryNameFor(budget.categoryId)
                    ?: stringResource(R.string.budget_unknown_category),
            isDeleting = state.isDeleting,
            hasError = state.hasOperationError,
            onConfirm = {
                onAction(BudgetUiAction.ConfirmDeletion)
            },
            onDismiss = {
                onAction(BudgetUiAction.CancelDeletion)
            },
        )
    }
}
