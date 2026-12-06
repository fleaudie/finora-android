package com.fleaudie.finora.feature.transactions

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R
import com.fleaudie.finora.ui.components.FinoraScreen

@Composable
fun TransactionsScreen(modifier: Modifier = Modifier) {
    FinoraScreen(
        title = stringResource(R.string.transactions_title),
        description = stringResource(R.string.transactions_description),
        modifier = modifier,
    )
}
