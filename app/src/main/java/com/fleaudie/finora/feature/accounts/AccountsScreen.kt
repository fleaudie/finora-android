package com.fleaudie.finora.feature.accounts

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R
import com.fleaudie.finora.ui.components.FinoraScreen

@Composable
fun AccountsScreen(modifier: Modifier = Modifier) {
    FinoraScreen(
        title = stringResource(R.string.accounts_title),
        description = stringResource(R.string.accounts_description),
        modifier = modifier,
    )
}
