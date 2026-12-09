package com.fleaudie.finora.feature.budget.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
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
import com.fleaudie.finora.feature.budget.BudgetFormState
import com.fleaudie.finora.feature.budget.BudgetUiAction
import com.fleaudie.finora.feature.budget.BudgetUiState

@Composable
internal fun BudgetFormDialog(
    state: BudgetUiState,
    form: BudgetFormState,
    onAction: (BudgetUiAction) -> Unit,
) {
    AlertDialog(
        onDismissRequest = {
            onAction(BudgetUiAction.CloseForm)
        },
        title = {
            Text(
                stringResource(
                    if (form.isEditing) {
                        R.string.budget_edit
                    } else {
                        R.string.budget_create
                    },
                ),
            )
        },
        text = {
            BudgetFormFields(
                state = state,
                form = form,
                onAction = onAction,
            )
        },
        confirmButton = {
            Button(
                enabled =
                    !state.isBusy &&
                        !state.isLoading &&
                        !state.hasLoadError &&
                        state.availableCategories.any {
                            it.id == form.categoryId
                        } &&
                        form.amountInput.isNotBlank(),
                onClick = {
                    onAction(BudgetUiAction.SaveBudget)
                },
            ) {
                Text(
                    stringResource(
                        if (state.isSaving) {
                            R.string.budget_saving
                        } else {
                            R.string.budget_save
                        },
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(
                enabled = !state.isBusy,
                onClick = {
                    onAction(BudgetUiAction.CloseForm)
                },
            ) {
                Text(stringResource(R.string.budget_cancel))
            }
        },
    )
}

@Composable
private fun BudgetFormFields(
    state: BudgetUiState,
    form: BudgetFormState,
    onAction: (BudgetUiAction) -> Unit,
) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        BudgetCategoryField(
            state = state,
            form = form,
            onAction = onAction,
        )

        BudgetCurrencyField(
            state = state,
            form = form,
            onAction = onAction,
        )

        OutlinedTextField(
            value = form.amountInput,
            onValueChange = {
                onAction(BudgetUiAction.AmountChanged(it))
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isBusy,
            singleLine = true,
            label = {
                Text(stringResource(R.string.budget_amount))
            },
            keyboardOptions =
                KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                ),
        )

        if (form.hasValidationError) {
            Text(
                text = stringResource(R.string.budget_validation_error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        if (state.hasOperationError) {
            Text(
                text = stringResource(R.string.budget_operation_error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun BudgetCategoryField(
    state: BudgetUiState,
    form: BudgetFormState,
    onAction: (BudgetUiAction) -> Unit,
) {
    val categories = state.availableCategories

    BudgetOptionSelector(
        label = stringResource(R.string.budget_category),
        selectedLabel =
            categories
                .firstOrNull {
                    it.id == form.categoryId
                }?.name
                ?: stringResource(R.string.budget_select_category),
        options =
            categories.map {
                it.id to it.name
            },
        enabled = !state.isBusy,
        onSelected = {
            onAction(BudgetUiAction.CategoryChanged(it))
        },
    )

    if (categories.isEmpty()) {
        Text(
            text = stringResource(R.string.budget_no_categories),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
private fun BudgetCurrencyField(
    state: BudgetUiState,
    form: BudgetFormState,
    onAction: (BudgetUiAction) -> Unit,
) {
    val currencies =
        state.availableCurrencies.ifEmpty {
            listOf("TRY")
        }

    BudgetOptionSelector(
        label = stringResource(R.string.budget_currency),
        selectedLabel = form.currencyCode,
        options = currencies.map { it to it },
        enabled = !state.isBusy,
        onSelected = {
            if (it != form.currencyCode) {
                onAction(BudgetUiAction.CurrencyChanged(it))
            }
        },
    )
}

@Composable
private fun BudgetOptionSelector(
    label: String,
    selectedLabel: String,
    options: List<Pair<String, String>>,
    enabled: Boolean,
    onSelected: (String) -> Unit,
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
        )

        Box {
            OutlinedButton(
                onClick = { expanded = true },
                enabled = enabled && options.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(selectedLabel)
            }

            DropdownMenu(
                expanded = expanded && enabled,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { (value, displayLabel) ->
                    DropdownMenuItem(
                        text = { Text(displayLabel) },
                        onClick = {
                            expanded = false
                            onSelected(value)
                        },
                    )
                }
            }
        }
    }
}
