package com.fleaudie.finora.feature.budget.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.core.model.BudgetStatus
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.text.NumberFormat

@Composable
internal fun BudgetCard(
    progress: BudgetProgress,
    categoryName: String,
    canEdit: Boolean,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColor = budgetStatusColor(progress.status)

    Card(
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BudgetCardHeader(
                categoryName = categoryName,
                status = progress.status,
                statusColor = statusColor,
            )

            BudgetProgressIndicator(
                progress = progress,
                statusColor = statusColor,
            )

            BudgetUsageDetails(progress = progress)

            BudgetCardActions(
                canEdit = canEdit,
                canDelete = canDelete,
                onEdit = onEdit,
                onDelete = onDelete,
            )
        }
    }
}

@Composable
private fun budgetStatusColor(status: BudgetStatus): Color =
    when (status) {
        BudgetStatus.NORMAL ->
            MaterialTheme.colorScheme.primary

        BudgetStatus.WARNING ->
            MaterialTheme.colorScheme.tertiary

        BudgetStatus.LIMIT_REACHED,
        BudgetStatus.EXCEEDED,
        -> MaterialTheme.colorScheme.error
    }

private fun budgetStatusLabel(status: BudgetStatus): Int =
    when (status) {
        BudgetStatus.NORMAL ->
            R.string.budget_status_normal

        BudgetStatus.WARNING ->
            R.string.budget_status_warning

        BudgetStatus.LIMIT_REACHED ->
            R.string.budget_status_limit_reached

        BudgetStatus.EXCEEDED ->
            R.string.budget_status_exceeded
    }

@Composable
private fun BudgetCardHeader(
    categoryName: String,
    status: BudgetStatus,
    statusColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = categoryName,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f),
        )

        Text(
            text = stringResource(budgetStatusLabel(status)),
            style = MaterialTheme.typography.labelMedium,
            color = statusColor,
        )
    }
}

@Composable
private fun BudgetProgressIndicator(
    progress: BudgetProgress,
    statusColor: Color,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text =
                stringResource(
                    R.string.budget_spent_of_limit,
                    progress.spentAmount?.let(MoneyFormatter::format)
                        ?: stringResource(R.string.dashboard_amount_unavailable),
                    MoneyFormatter.format(progress.budget.amount),
                ),
            style = MaterialTheme.typography.titleLarge,
        )

        LinearProgressIndicator(
            progress = {
                (progress.usagePercentage / 100.0)
                    .coerceIn(0.0, 1.0)
                    .toFloat()
            },
            modifier = Modifier.fillMaxWidth(),
            color = statusColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    }
}

@Composable
private fun BudgetUsageDetails(progress: BudgetProgress) {
    val percentage =
        NumberFormat
            .getPercentInstance()
            .apply {
                maximumFractionDigits = 2
            }.format(progress.usagePercentage / 100.0)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = stringResource(R.string.budget_remaining),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Text(
                text =
                    progress.remainingAmount?.let(MoneyFormatter::format)
                        ?: stringResource(R.string.dashboard_amount_unavailable),
                style = MaterialTheme.typography.titleMedium,
                color =
                    if (progress.status == BudgetStatus.EXCEEDED) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
            )
        }

        Text(
            text =
                stringResource(
                    R.string.budget_percentage_used,
                    percentage,
                ),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun BudgetCardActions(
    canEdit: Boolean,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        IconButton(
            enabled = canEdit,
            onClick = onEdit,
        ) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription =
                    stringResource(R.string.budget_edit),
            )
        }

        IconButton(
            enabled = canDelete,
            onClick = onDelete,
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription =
                    stringResource(R.string.budget_delete),
            )
        }
    }
}
