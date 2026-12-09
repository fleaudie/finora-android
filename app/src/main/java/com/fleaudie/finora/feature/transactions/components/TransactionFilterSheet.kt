package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.feature.transactions.TransactionFilter
import com.fleaudie.finora.feature.transactions.TransactionsUiState
import com.fleaudie.finora.feature.transactions.isValidDateRange
import com.fleaudie.finora.feature.transactions.labelRes
import com.fleaudie.finora.feature.transactions.startOfDay
import com.fleaudie.finora.feature.transactions.startOfNextDay

private const val ALL_OPTION = ""

private data class FilterDraft(
    val type: TransactionType? = null,
    val accountId: String? = null,
    val categoryId: String? = null,
    val from: Long? = null,
    val until: Long? = null,
) {
    val isValid: Boolean
        get() = isValidDateRange(from, until)

    fun toFilter(): TransactionFilter =
        TransactionFilter(
            type = type,
            accountId = accountId,
            categoryId = categoryId,
            fromInclusive = from?.let(::startOfDay),
            untilExclusive = until?.let(::startOfNextDay),
        )
}

private fun TransactionFilter.toDraft(): FilterDraft =
    FilterDraft(
        type = type,
        accountId = accountId,
        categoryId = categoryId,
        from = fromInclusive,
        until = untilExclusive?.minus(1),
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionFilterSheet(
    state: TransactionsUiState,
    onApply: (TransactionFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    var draft by remember(state.filter) {
        mutableStateOf(state.filter.toDraft())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FilterSheetHeader(
                onReset = { draft = FilterDraft() },
            )

            FilterTypeSelector(
                selectedType = draft.type,
                onSelected = {
                    draft =
                        draft.copy(
                            type = it,
                            categoryId = null,
                        )
                },
            )

            FilterRelationFields(
                state = state,
                draft = draft,
                onChanged = { draft = it },
            )

            TransactionFilterDateFields(
                from = draft.from,
                until = draft.until,
                onFromChanged = {
                    draft = draft.copy(from = it)
                },
                onUntilChanged = {
                    draft = draft.copy(until = it)
                },
            )

            FilterSheetActions(
                draft = draft,
                onApply = onApply,
                onDismiss = onDismiss,
            )
        }
    }
}

@Composable
private fun FilterSheetHeader(onReset: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.transaction_filter_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.weight(1f),
        )

        TextButton(onClick = onReset) {
            Text(stringResource(R.string.transaction_filter_reset))
        }
    }
}

@Composable
private fun FilterTypeSelector(
    selectedType: TransactionType?,
    onSelected: (TransactionType?) -> Unit,
) {
    Text(
        text = stringResource(R.string.transaction_filter_type),
        style = MaterialTheme.typography.labelLarge,
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedType == null,
            onClick = { onSelected(null) },
            label = {
                Text(stringResource(R.string.transaction_filter_all))
            },
        )

        TransactionType.entries.forEach { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = { onSelected(type) },
                label = {
                    Text(stringResource(type.labelRes))
                },
            )
        }
    }
}

@Composable
private fun FilterRelationFields(
    state: TransactionsUiState,
    draft: FilterDraft,
    onChanged: (FilterDraft) -> Unit,
) {
    val accountOptions =
        listOf(
            ALL_OPTION to
                stringResource(R.string.transaction_filter_all_accounts),
        ) + state.accounts.map { it.id to it.name }

    TransactionSelector(
        label = stringResource(R.string.transaction_account),
        selectedId = draft.accountId ?: ALL_OPTION,
        options = accountOptions,
        onSelected = { id ->
            onChanged(
                draft.copy(accountId = id.ifEmpty { null }),
            )
        },
        enabled = true,
    )

    if (draft.type != TransactionType.TRANSFER) {
        FilterCategorySelector(
            state = state,
            draft = draft,
            onChanged = onChanged,
        )
    }
}

@Composable
private fun FilterCategorySelector(
    state: TransactionsUiState,
    draft: FilterDraft,
    onChanged: (FilterDraft) -> Unit,
) {
    val categoryType =
        when (draft.type) {
            TransactionType.INCOME -> CategoryType.INCOME
            TransactionType.EXPENSE -> CategoryType.EXPENSE
            else -> null
        }

    val categories =
        state.categories.filter {
            categoryType == null || it.type == categoryType
        }

    val categoryOptions =
        listOf(
            ALL_OPTION to
                stringResource(R.string.transaction_filter_all_categories),
        ) + categories.map { it.id to it.name }

    TransactionSelector(
        label = stringResource(R.string.transaction_category),
        selectedId = draft.categoryId ?: ALL_OPTION,
        options = categoryOptions,
        onSelected = { id ->
            onChanged(
                draft.copy(categoryId = id.ifEmpty { null }),
            )
        },
        enabled = true,
    )
}

@Composable
private fun FilterSheetActions(
    draft: FilterDraft,
    onApply: (TransactionFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!draft.isValid) {
        Text(
            text = stringResource(R.string.transaction_filter_invalid_dates),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }

    Button(
        onClick = { onApply(draft.toFilter()) },
        modifier = Modifier.fillMaxWidth(),
        enabled = draft.isValid,
    ) {
        Text(stringResource(R.string.transaction_filter_apply))
    }

    TextButton(
        onClick = onDismiss,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(stringResource(R.string.account_cancel))
    }
}
