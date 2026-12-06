package com.fleaudie.finora.feature.categories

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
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
import com.fleaudie.finora.feature.categories.components.CategoriesEmptyState
import com.fleaudie.finora.feature.categories.components.CategoriesSummaryCard
import com.fleaudie.finora.feature.categories.components.CategoryCard
import com.fleaudie.finora.feature.categories.components.CategoryForm
import com.fleaudie.finora.feature.categories.components.CategoryTypeSelector
import com.fleaudie.finora.ui.theme.FinoraTheme

@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    CategoriesContent(
        state = state,
        onBack = onBack,
        onEvent = viewModel::onEvent,
        modifier = modifier,
    )

    formState?.let { form ->
        CategoryForm(
            state = form,
            isSaving = state.isSaving,
            onEvent = viewModel::onEvent,
            onFormEvent = viewModel::onFormEvent,
        )
    }
}

@Composable
private fun CategoriesContent(
    state: CategoriesUiState,
    onBack: () -> Unit,
    onEvent: (CategoriesEvent) -> Unit,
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
        CategoriesHeader(
            onBack = onBack,
            onCreateCategory = {
                onEvent(CategoriesEvent.CreateClicked)
            },
            enabled = !state.isLoading && !state.isSaving,
        )

        if (state.hasError) {
            CategoriesError(
                onDismiss = {
                    onEvent(CategoriesEvent.ErrorDismissed)
                },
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
            CategoriesList(
                state = state,
                onEvent = onEvent,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CategoriesHeader(
    onBack: () -> Unit,
    onCreateCategory: () -> Unit,
    enabled: Boolean,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.categories_title),
                style = MaterialTheme.typography.headlineLarge,
            )

            Text(
                text = stringResource(R.string.categories_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FilledTonalIconButton(
            onClick = onCreateCategory,
            enabled = enabled,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.category_create),
            )
        }
    }
}

@Composable
private fun CategoriesList(
    state: CategoriesUiState,
    onEvent: (CategoriesEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            CategoriesSummaryCard(
                incomeCount = state.activeIncomeCount,
                expenseCount = state.activeExpenseCount,
            )
        }

        item {
            CategoriesFilters(
                state = state,
                onEvent = onEvent,
            )
        }

        if (state.visibleCategories.isEmpty()) {
            item {
                CategoriesEmptyState(
                    showArchived = state.showArchived,
                    onCreateCategory = {
                        onEvent(CategoriesEvent.CreateClicked)
                    },
                )
            }
        }

        items(
            items = state.visibleCategories,
            key = { it.id },
        ) { category ->
            CategoryCard(
                category = category,
                onClick = {
                    onEvent(CategoriesEvent.EditClicked(category))
                },
            )
        }
    }
}

@Composable
private fun CategoriesFilters(
    state: CategoriesUiState,
    onEvent: (CategoriesEvent) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CategoryTypeSelector(
            selectedType = state.selectedType,
            onTypeSelected = {
                onEvent(CategoriesEvent.TypeSelected(it))
            },
            enabled = !state.isSaving,
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = !state.showArchived,
                onClick = {
                    onEvent(CategoriesEvent.ArchivedFilterChanged(false))
                },
                label = {
                    Text(stringResource(R.string.category_active))
                },
            )

            FilterChip(
                selected = state.showArchived,
                onClick = {
                    onEvent(CategoriesEvent.ArchivedFilterChanged(true))
                },
                label = {
                    Text(stringResource(R.string.category_archived))
                },
            )
        }
    }
}

@Composable
private fun CategoriesError(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.category_operation_error),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
        )

        TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.category_dismiss))
        }
    }
}
