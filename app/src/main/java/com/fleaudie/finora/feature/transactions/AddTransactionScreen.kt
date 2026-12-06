package com.fleaudie.finora.feature.transactions

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R
import com.fleaudie.finora.ui.components.FinoraScreen

@Composable
fun AddTransactionScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FinoraScreen(
        title = stringResource(R.string.add_transaction_title),
        description =
            stringResource(
                R.string.add_transaction_description,
            ),
        modifier = modifier,
    ) {
        IconButton(
            onClick = onBackClick,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = stringResource(R.string.action_back),
            )
        }
    }
}
