package com.fleaudie.finora.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.fleaudie.finora.ui.theme.FinoraTheme

@Composable
fun FinoraScreen(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(FinoraTheme.spacing.ScreenPadding),
        verticalArrangement =
            Arrangement.spacedBy(
                FinoraTheme.spacing.ExtraLarge,
            ),
    ) {
        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    FinoraTheme.spacing.ExtraSmall,
                ),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )

            description?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        content()
    }
}
