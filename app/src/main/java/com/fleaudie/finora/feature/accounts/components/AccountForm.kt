package com.fleaudie.finora.feature.accounts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.accounts.AccountFormEvent
import com.fleaudie.finora.feature.accounts.AccountFormState
import com.fleaudie.finora.feature.accounts.AccountsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AccountForm(
    state: AccountFormState,
    isSaving: Boolean,
    viewModel: AccountsViewModel,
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
                        if (state.originalAccount == null) {
                            R.string.account_create
                        } else {
                            R.string.account_edit
                        },
                    ),
                style = MaterialTheme.typography.headlineSmall,
            )

            AccountFormFields(
                state = state,
                isSaving = isSaving,
                viewModel = viewModel,
            )

            AccountFormActions(
                state = state,
                isSaving = isSaving,
                viewModel = viewModel,
            )
        }
    }
}

@Composable
private fun AccountFormFields(
    state: AccountFormState,
    isSaving: Boolean,
    viewModel: AccountsViewModel,
) {
    OutlinedTextField(
        value = state.name,
        onValueChange = {
            viewModel.onFormEvent(
                AccountFormEvent.NameChanged(it),
            )
        },
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.account_name))
        },
        singleLine = true,
        enabled = !isSaving,
    )

    Text(
        text = stringResource(R.string.account_type),
        style = MaterialTheme.typography.titleSmall,
    )

    AccountTypeSelector(
        selectedType = state.type,
        onTypeSelected = {
            viewModel.onFormEvent(
                AccountFormEvent.TypeChanged(it),
            )
        },
        enabled = !isSaving,
    )

    CurrencySelector(
        selectedCurrency = state.currencyCode,
        onCurrencySelected = {
            viewModel.onFormEvent(
                AccountFormEvent.CurrencyChanged(it),
            )
        },
        enabled = !isSaving,
    )

    OpeningBalanceField(
        balance = state.openingBalance,
        onBalanceChanged = {
            viewModel.onFormEvent(
                AccountFormEvent.BalanceChanged(it),
            )
        },
        enabled = !isSaving,
    )

    if (state.hasValidationError) {
        Text(
            text = stringResource(R.string.account_validation_error),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun OpeningBalanceField(
    balance: String,
    onBalanceChanged: (String) -> Unit,
    enabled: Boolean,
) {
    OutlinedTextField(
        value = balance,
        onValueChange = onBalanceChanged,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.account_opening_balance))
        },
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Text,
            ),
        singleLine = true,
        enabled = enabled,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencySelector(
    selectedCurrency: String,
    onCurrencySelected: (String) -> Unit,
    enabled: Boolean,
) {
    val currencies = listOf("TRY", "USD", "EUR", "GBP", "JPY")
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded && enabled,
        onExpandedChange = {
            if (enabled) expanded = it
        },
    ) {
        OutlinedTextField(
            value = selectedCurrency,
            onValueChange = {},
            modifier =
                Modifier
                    .fillMaxWidth()
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                        enabled = enabled,
                    ),
            readOnly = true,
            enabled = enabled,
            label = {
                Text(stringResource(R.string.account_currency))
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded && enabled,
                )
            },
        )

        ExposedDropdownMenu(
            expanded = expanded && enabled,
            onDismissRequest = { expanded = false },
        ) {
            currencies.forEach { currency ->
                DropdownMenuItem(
                    text = { Text(currency) },
                    onClick = {
                        onCurrencySelected(currency)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun AccountFormActions(
    state: AccountFormState,
    isSaving: Boolean,
    viewModel: AccountsViewModel,
) {
    Button(
        onClick = viewModel::saveAccount,
        modifier = Modifier.fillMaxWidth(),
        enabled = !isSaving,
    ) {
        if (isSaving) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.padding(4.dp),
            )
        } else {
            Text(stringResource(R.string.account_save))
        }
    }

    state.originalAccount?.let { account ->
        OutlinedButton(
            onClick = {
                viewModel.toggleArchiveStatus(account)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isSaving,
        ) {
            Text(
                text =
                    stringResource(
                        if (account.isArchived) {
                            R.string.account_restore
                        } else {
                            R.string.account_archive
                        },
                    ),
            )
        }
    }

    TextButton(
        onClick = viewModel::closeForm,
        modifier = Modifier.fillMaxWidth(),
        enabled = !isSaving,
    ) {
        Text(stringResource(R.string.account_cancel))
    }
}
