package com.fleaudie.finora.feature.transactions

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.ui.components.FinoraScreen

@Composable
fun TransactionsScreen(
    onManageCategories: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FinoraScreen(
        title = stringResource(R.string.transactions_title),
        description = stringResource(R.string.transactions_description),
        modifier = modifier,
    ) {
        OutlinedButton(onClick = onManageCategories) {
            Icon(
                imageVector = Icons.Default.Category,
                contentDescription = null,
            )

            Text(
                text = stringResource(R.string.categories_title),
                modifier = Modifier.padding(start = 8.dp),
            )
        }
    }
}
