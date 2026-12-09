package com.fleaudie.finora.feature.budget.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.core.os.ConfigurationCompat
import com.fleaudie.finora.R
import com.fleaudie.finora.feature.budget.BudgetUiAction
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun BudgetMonthSelector(
    month: YearMonth,
    enabled: Boolean,
    onAction: (BudgetUiAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val configuration = LocalConfiguration.current

    val locale =
        ConfigurationCompat.getLocales(configuration)[0]
            ?: Locale.ROOT

    val monthLabel =
        remember(month, locale) {
            month.format(
                DateTimeFormatter.ofPattern("MMMM yyyy", locale),
            )
        }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                enabled = enabled,
                onClick = {
                    onAction(BudgetUiAction.PreviousMonth)
                },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription =
                        stringResource(R.string.budget_previous_month),
                )
            }

            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleLarge,
            )

            IconButton(
                enabled = enabled,
                onClick = {
                    onAction(BudgetUiAction.NextMonth)
                },
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription =
                        stringResource(R.string.budget_next_month),
                )
            }
        }

        TextButton(
            enabled = enabled,
            onClick = {
                onAction(BudgetUiAction.CurrentMonth)
            },
        ) {
            Text(stringResource(R.string.budget_current_month))
        }
    }
}
