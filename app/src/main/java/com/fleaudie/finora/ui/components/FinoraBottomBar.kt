package com.fleaudie.finora.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.navigation.FinoraDestination

@Composable
fun FinoraBottomBar(
    currentRoute: String?,
    onDestinationClick: (FinoraDestination) -> Unit,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        FinoraDestination.entries.forEachIndexed { index, destination ->
            if (index == 2) {
                AddTransactionButton(
                    onClick = onAddTransactionClick,
                    modifier = Modifier.weight(1f),
                )
            }

            FinoraNavigationItem(
                destination = destination,
                selected = currentRoute == destination.route,
                onClick = {
                    onDestinationClick(destination)
                },
            )
        }
    }
}

@Composable
private fun RowScope.FinoraNavigationItem(
    destination: FinoraDestination,
    selected: Boolean,
    onClick: () -> Unit,
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
            )
        },
        label = {
            Text(
                text = stringResource(destination.labelRes),
                style = MaterialTheme.typography.labelSmall,
            )
        },
        alwaysShowLabel = true,
        colors =
            NavigationBarItemDefaults.colors(
                selectedIconColor =
                    MaterialTheme.colorScheme.onPrimaryContainer,
                selectedTextColor =
                    MaterialTheme.colorScheme.primary,
                indicatorColor =
                    MaterialTheme.colorScheme.primaryContainer,
                unselectedIconColor =
                    MaterialTheme.colorScheme.onSurfaceVariant,
                unselectedTextColor =
                    MaterialTheme.colorScheme.onSurfaceVariant,
            ),
    )
}

@Composable
private fun AddTransactionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        FloatingActionButton(
            onClick = onClick,
            modifier = Modifier.size(52.dp),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription =
                    stringResource(
                        R.string.add_transaction_title,
                    ),
                modifier = Modifier.size(28.dp),
            )
        }
    }
}
