package com.fleaudie.finora.feature.analytics.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.AnalyticsPeriod
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AnalyticsDateRangeDialog(
    period: AnalyticsPeriod,
    onDismiss: () -> Unit,
    onConfirm: (LocalDate, LocalDate) -> Unit,
) {
    val pickerState =
        rememberDateRangePickerState(
            initialSelectedStartDateMillis =
                AnalyticsDatePickerMapper.toPickerMillis(
                    period.startDate,
                ),
            initialSelectedEndDateMillis =
                AnalyticsDatePickerMapper.toPickerMillis(
                    period.endDateInclusive,
                ),
        )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            AnalyticsDateRangeConfirmButton(
                startMillis = pickerState.selectedStartDateMillis,
                endMillis = pickerState.selectedEndDateMillis,
                onConfirm = onConfirm,
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(
                        R.string.analytics_cancel_date_range,
                    ),
                )
            }
        },
    ) {
        DateRangePicker(
            state = pickerState,
            modifier = Modifier.heightIn(max = 500.dp),
        )
    }
}

@Composable
private fun AnalyticsDateRangeConfirmButton(
    startMillis: Long?,
    endMillis: Long?,
    onConfirm: (LocalDate, LocalDate) -> Unit,
) {
    val isValid =
        startMillis != null &&
            endMillis != null &&
            startMillis <= endMillis

    TextButton(
        enabled = isValid,
        onClick = {
            if (
                startMillis != null &&
                endMillis != null &&
                startMillis <= endMillis
            ) {
                onConfirm(
                    AnalyticsDatePickerMapper.fromPickerMillis(
                        startMillis,
                    ),
                    AnalyticsDatePickerMapper.fromPickerMillis(
                        endMillis,
                    ),
                )
            }
        },
    ) {
        Text(
            stringResource(
                R.string.analytics_apply_date_range,
            ),
        )
    }
}
