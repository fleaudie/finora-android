package com.fleaudie.finora.feature.categories.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.categories.CategoriesEvent
import com.fleaudie.finora.feature.categories.CategoryFormState

@Composable
internal fun CategoryFormActions(
    state: CategoryFormState,
    isSaving: Boolean,
    onEvent: (CategoriesEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = {
                onEvent(CategoriesEvent.SaveClicked)
            },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Text(stringResource(R.string.category_save))
            }
        }

        state.originalCategory?.let { category ->
            OutlinedButton(
                onClick = {
                    onEvent(
                        CategoriesEvent.ArchiveStatusClicked(category),
                    )
                },
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    stringResource(
                        if (category.isArchived) {
                            R.string.category_restore
                        } else {
                            R.string.category_archive
                        },
                    ),
                )
            }
        }

        TextButton(
            onClick = {
                onEvent(CategoriesEvent.FormDismissed)
            },
            enabled = !isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.category_cancel))
        }
    }
}
