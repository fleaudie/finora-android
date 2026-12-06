package com.fleaudie.finora.feature.dashboard

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R
import com.fleaudie.finora.ui.components.FinoraScreen

@Composable
fun DashboardScreen(modifier: Modifier = Modifier) {
    FinoraScreen(
        title = stringResource(R.string.dashboard_title),
        description = stringResource(R.string.dashboard_description),
        modifier = modifier,
    )
}
