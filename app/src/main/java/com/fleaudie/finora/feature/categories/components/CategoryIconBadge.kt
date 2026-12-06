package com.fleaudie.finora.feature.categories.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.feature.categories.imageVector
import com.fleaudie.finora.feature.categories.toComposeColor

@Composable
internal fun CategoryIconBadge(
    icon: CategoryIcon,
    color: CategoryColor,
    modifier: Modifier = Modifier,
) {
    val categoryColor =
        color.toComposeColor(
            darkTheme = isSystemInDarkTheme(),
        )

    Surface(
        modifier = modifier.size(48.dp),
        shape = MaterialTheme.shapes.medium,
        color = categoryColor.copy(alpha = 0.14f),
        contentColor = categoryColor,
    ) {
        Box(
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon.imageVector,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}
