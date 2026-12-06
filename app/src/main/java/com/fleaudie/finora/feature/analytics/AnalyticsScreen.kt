package com.fleaudie.finora.feature.analytics

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R
import com.fleaudie.finora.ui.components.FinoraScreen

@Composable
fun AnalyticsScreen(modifier: Modifier = Modifier) {
    FinoraScreen(
        title = stringResource(R.string.analytics_title),
        description = stringResource(R.string.analytics_description),
        modifier = modifier,
    )
}
