package com.fleaudie.finora.feature.accounts.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.feature.accounts.icon
import com.fleaudie.finora.feature.accounts.labelRes

@Composable
internal fun AccountTypeSelector(
    selectedType: AccountType,
    onTypeSelected: (AccountType) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AccountType.entries.chunked(2).forEach { types ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                types.forEach { type ->
                    AccountTypeOption(
                        type = type,
                        selected = selectedType == type,
                        onClick = { onTypeSelected(type) },
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AccountTypeOption(
    type: AccountType,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier =
            modifier.semantics {
                this.selected = selected
                role = Role.RadioButton
            },
        shape = MaterialTheme.shapes.medium,
        color =
            if (selected) {
                colors.primaryContainer
            } else {
                colors.surface
            },
        contentColor =
            if (selected) {
                colors.onPrimaryContainer
            } else {
                colors.onSurface
            },
        border =
            BorderStroke(
                width = 1.dp,
                color =
                    if (selected) {
                        colors.primary
                    } else {
                        colors.outlineVariant
                    },
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = null,
            )

            Text(
                text = stringResource(type.labelRes),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
