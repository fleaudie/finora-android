package com.fleaudie.finora.feature.categories.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.feature.categories.imageVector
import com.fleaudie.finora.feature.categories.labelRes

private const val ICONS_PER_ROW = 6

@Composable
internal fun CategoryIconSelector(
    selectedIcon: CategoryIcon,
    onIconSelected: (CategoryIcon) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CategoryIcon.entries.chunked(ICONS_PER_ROW).forEach { icons ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                icons.forEach { icon ->
                    CategoryIconOption(
                        icon = icon,
                        selected = selectedIcon == icon,
                        onClick = { onIconSelected(icon) },
                        enabled = enabled,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryIconOption(
    icon: CategoryIcon,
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
            modifier
                .aspectRatio(1f)
                .semantics {
                    this.selected = selected
                    role = Role.RadioButton
                },
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.primaryContainer else colors.surface,
        contentColor =
            if (selected) {
                colors.onPrimaryContainer
            } else {
                colors.onSurfaceVariant
            },
        border =
            BorderStroke(
                width = 1.dp,
                color = if (selected) colors.primary else colors.outlineVariant,
            ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon.imageVector,
                contentDescription = stringResource(icon.labelRes),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
