package com.fleaudie.finora.feature.categories.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.feature.categories.labelRes
import com.fleaudie.finora.feature.categories.toComposeColor

private const val COLORS_PER_ROW = 3

@Composable
internal fun CategoryColorSelector(
    selectedColor: CategoryColor,
    onColorSelected: (CategoryColor) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CategoryColor.entries.chunked(COLORS_PER_ROW).forEach { colors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                colors.forEach { color ->
                    CategoryColorOption(
                        color = color,
                        selected = selectedColor == color,
                        onClick = { onColorSelected(color) },
                        enabled = enabled,
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryColorOption(
    color: CategoryColor,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    val composeColor = color.toComposeColor(isSystemInDarkTheme())
    val label = stringResource(color.labelRes)

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier =
            Modifier
                .size(48.dp)
                .semantics {
                    contentDescription = label
                    this.selected = selected
                    role = Role.RadioButton
                },
        shape = CircleShape,
        color = composeColor,
        border =
            if (selected) {
                BorderStroke(
                    2.dp,
                    MaterialTheme.colorScheme.onSurface,
                )
            } else {
                null
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint =
                        if (composeColor.luminance() > 0.179f) {
                            Color.Black
                        } else {
                            Color.White
                        },
                )
            }
        }
    }
}
