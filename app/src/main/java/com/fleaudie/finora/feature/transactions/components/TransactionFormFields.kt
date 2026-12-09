package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.feature.transactions.TransactionFormEvent
import com.fleaudie.finora.feature.transactions.TransactionFormState
import com.fleaudie.finora.feature.transactions.TransactionsUiState

@Composable
internal fun TransactionFormFields(
    state: TransactionsUiState,
    form: TransactionFormState,
    onEvent: (TransactionFormEvent) -> Unit,
) {
    val enabled = !state.isBusy

    TransactionTypeSelector(
        selectedType = form.type,
        onTypeSelected = {
            onEvent(TransactionFormEvent.TypeChanged(it))
        },
        enabled = enabled,
    )

    TransactionAmountField(
        amount = form.amount,
        currencyCode = state.selectedCurrencyCode,
        onAmountChanged = {
            onEvent(TransactionFormEvent.AmountChanged(it))
        },
        enabled = enabled,
    )

    TransactionRelationFields(
        state = state,
        form = form,
        onEvent = onEvent,
    )

    TransactionDateField(
        occurredAt = form.occurredAt,
        onDateSelected = {
            onEvent(TransactionFormEvent.DateChanged(it))
        },
        enabled = enabled,
    )

    OutlinedTextField(
        value = form.note,
        onValueChange = {
            onEvent(TransactionFormEvent.NoteChanged(it))
        },
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.transaction_note))
        },
        minLines = 2,
        maxLines = 4,
        enabled = enabled,
    )
}

@Composable
private fun TransactionAmountField(
    amount: String,
    currencyCode: String?,
    onAmountChanged: (String) -> Unit,
    enabled: Boolean,
) {
    OutlinedTextField(
        value = amount,
        onValueChange = onAmountChanged,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.transaction_amount))
        },
        suffix = {
            currencyCode?.let {
                Text(it)
            }
        },
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
            ),
        textStyle = MaterialTheme.typography.headlineSmall,
        singleLine = true,
        enabled = enabled,
    )
}

@Composable
private fun TransactionRelationFields(
    state: TransactionsUiState,
    form: TransactionFormState,
    onEvent: (TransactionFormEvent) -> Unit,
) {
    TransactionSelector(
        label = stringResource(R.string.transaction_account),
        selectedId = form.accountId,
        options =
            state.activeAccounts.map {
                it.id to it.name
            },
        onSelected = {
            onEvent(TransactionFormEvent.AccountChanged(it))
        },
        enabled = !state.isBusy,
    )

    if (form.type == TransactionType.TRANSFER) {
        TransactionSelector(
            label = stringResource(R.string.transaction_destination_account),
            selectedId = form.destinationAccountId,
            options =
                state.availableDestinationAccounts.map {
                    it.id to it.name
                },
            onSelected = {
                onEvent(
                    TransactionFormEvent.DestinationAccountChanged(it),
                )
            },
            enabled = !state.isBusy,
        )
    } else {
        TransactionSelector(
            label = stringResource(R.string.transaction_category),
            selectedId = form.categoryId,
            options =
                state.availableCategories.map {
                    it.id to it.name
                },
            onSelected = {
                onEvent(TransactionFormEvent.CategoryChanged(it))
            },
            enabled = !state.isBusy,
        )
    }

    TransactionRelationHint(state, form)
}

@Composable
private fun TransactionRelationHint(
    state: TransactionsUiState,
    form: TransactionFormState,
) {
    val message =
        when {
            state.activeAccounts.isEmpty() ->
                R.string.transaction_requires_account

            form.type == TransactionType.TRANSFER ->
                if (state.availableDestinationAccounts.isEmpty()) {
                    R.string.transaction_requires_destination
                } else {
                    null
                }

            state.availableCategories.isEmpty() ->
                R.string.transaction_requires_category

            else -> null
        }

    message?.let {
        Text(
            text = stringResource(it),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
