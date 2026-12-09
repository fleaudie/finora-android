package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TransactionSelector(
    label: String,
    selectedId: String?,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }

    val canSelect = enabled && options.isNotEmpty()

    val selectedLabel =
        options.firstOrNull { it.first == selectedId }?.second.orEmpty()

    ExposedDropdownMenuBox(
        expanded = expanded && canSelect,
        onExpandedChange = {
            if (canSelect) expanded = it
        },
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = selectedLabel,
            onValueChange = {},
            modifier =
                Modifier
                    .fillMaxWidth()
                    .menuAnchor(
                        type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                        enabled = canSelect,
                    ),
            readOnly = true,
            enabled = canSelect,
            singleLine = true,
            label = { Text(label) },
            placeholder = {
                Text(
                    stringResource(
                        if (options.isEmpty()) {
                            R.string.transaction_no_options
                        } else {
                            R.string.transaction_select_option
                        },
                    ),
                )
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded && canSelect,
                )
            },
        )

        ExposedDropdownMenu(
            expanded = expanded && canSelect,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        expanded = false
                        onSelected(id)
                    },
                )
            }
        }
    }
}
