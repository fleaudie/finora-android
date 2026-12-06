package com.fleaudie.finora.feature.categories.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.categories.CategoriesEvent
import com.fleaudie.finora.feature.categories.CategoryFormEvent
import com.fleaudie.finora.feature.categories.CategoryFormState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CategoryForm(
    state: CategoryFormState,
    isSaving: Boolean,
    onEvent: (CategoriesEvent) -> Unit,
    onFormEvent: (CategoryFormEvent) -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = {
            onEvent(CategoriesEvent.FormDismissed)
        },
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
                        if (state.originalCategory == null) {
                            R.string.category_create
                        } else {
                            R.string.category_edit
                        },
                    ),
                style = MaterialTheme.typography.headlineSmall,
            )

            CategoryFormPreview(state = state)

            CategoryFormFields(
                state = state,
                enabled = !isSaving,
                onFormEvent = onFormEvent,
            )

            CategoryAppearanceFields(
                state = state,
                enabled = !isSaving,
                onFormEvent = onFormEvent,
            )

            CategoryFormActions(
                state = state,
                isSaving = isSaving,
                onEvent = onEvent,
            )
        }
    }
}

@Composable
private fun CategoryFormFields(
    state: CategoryFormState,
    enabled: Boolean,
    onFormEvent: (CategoryFormEvent) -> Unit,
) {
    OutlinedTextField(
        value = state.name,
        onValueChange = {
            onFormEvent(CategoryFormEvent.NameChanged(it))
        },
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(stringResource(R.string.category_name))
        },
        singleLine = true,
        enabled = enabled,
        isError = state.hasValidationError,
        supportingText = {
            if (state.hasValidationError) {
                Text(stringResource(R.string.category_validation_error))
            }
        },
    )

    Text(
        text = stringResource(R.string.category_type),
        style = MaterialTheme.typography.titleSmall,
    )

    CategoryTypeSelector(
        selectedType = state.type,
        onTypeSelected = {
            onFormEvent(CategoryFormEvent.TypeChanged(it))
        },
        enabled = enabled && state.originalCategory == null,
    )

    if (state.originalCategory != null) {
        Text(
            text = stringResource(R.string.category_type_locked),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CategoryAppearanceFields(
    state: CategoryFormState,
    enabled: Boolean,
    onFormEvent: (CategoryFormEvent) -> Unit,
) {
    Text(
        text = stringResource(R.string.category_icon),
        style = MaterialTheme.typography.titleSmall,
    )

    CategoryIconSelector(
        selectedIcon = state.icon,
        onIconSelected = {
            onFormEvent(CategoryFormEvent.IconChanged(it))
        },
        enabled = enabled,
    )

    Text(
        text = stringResource(R.string.category_color),
        style = MaterialTheme.typography.titleSmall,
    )

    CategoryColorSelector(
        selectedColor = state.color,
        onColorSelected = {
            onFormEvent(CategoryFormEvent.ColorChanged(it))
        },
        enabled = enabled,
    )
}
