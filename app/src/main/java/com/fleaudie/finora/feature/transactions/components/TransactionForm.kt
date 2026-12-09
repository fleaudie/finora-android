package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.transactions.TransactionFormState
import com.fleaudie.finora.feature.transactions.TransactionsUiState
import com.fleaudie.finora.feature.transactions.TransactionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionForm(
    state: TransactionsUiState,
    form: TransactionFormState,
    viewModel: TransactionsViewModel,
) {
    ModalBottomSheet(
        onDismissRequest = viewModel::closeForm,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text =
                    stringResource(
                        if (form.isEditing) {
                            R.string.transaction_edit
                        } else {
                            R.string.add_transaction_title
                        },
                    ),
                style = MaterialTheme.typography.headlineSmall,
            )

            TransactionFormFields(
                state = state,
                form = form,
                onEvent = viewModel::onFormEvent,
            )

            TransactionFormMessages(
                state = state,
                form = form,
            )

            TransactionFormActions(
                state = state,
                form = form,
                viewModel = viewModel,
            )
        }
    }
}

@Composable
private fun TransactionFormMessages(
    state: TransactionsUiState,
    form: TransactionFormState,
) {
    if (form.hasValidationError) {
        Text(
            text = stringResource(R.string.transaction_validation_error),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }

    if (state.hasError) {
        Text(
            text = stringResource(R.string.transaction_operation_error),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun TransactionFormActions(
    state: TransactionsUiState,
    form: TransactionFormState,
    viewModel: TransactionsViewModel,
) {
    Button(
        onClick = viewModel::saveTransaction,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isBusy,
    ) {
        if (state.isSaving) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Text(stringResource(R.string.transaction_save))
        }
    }

    form.originalTransaction?.let { transaction ->
        TextButton(
            onClick = {
                viewModel.requestDeletion(transaction)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isBusy,
        ) {
            Text(
                text = stringResource(R.string.transaction_delete),
                color = MaterialTheme.colorScheme.error,
            )
        }
    }

    TextButton(
        onClick = viewModel::closeForm,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isBusy,
    ) {
        Text(stringResource(R.string.account_cancel))
    }
}
