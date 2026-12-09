package com.fleaudie.finora.feature.transactions.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fleaudie.finora.R
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

@Composable
internal fun TransactionDateField(
    occurredAt: Long,
    onDateSelected: (Long) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    displaySelectedDate: Boolean = true,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val formattedDate =
        DateFormat
            .getDateInstance(DateFormat.MEDIUM)
            .format(Date(occurredAt))

    OutlinedButton(
        onClick = { showDatePicker = true },
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
    ) {
        Icon(
            imageVector = Icons.Default.DateRange,
            contentDescription = null,
        )

        Text(
            text =
                if (displaySelectedDate) {
                    stringResource(
                        R.string.transaction_date_value,
                        formattedDate,
                    )
                } else {
                    stringResource(
                        R.string.transaction_filter_any_date,
                    )
                },
        )
    }

    if (showDatePicker) {
        TransactionDatePickerDialog(
            occurredAt = occurredAt,
            onDateSelected = {
                onDateSelected(it)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDatePickerDialog(
    occurredAt: Long,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val pickerState =
        rememberDatePickerState(
            initialSelectedDateMillis = toPickerDate(occurredAt),
        )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let {
                        onDateSelected(fromPickerDate(it, occurredAt))
                    }
                },
                enabled = pickerState.selectedDateMillis != null,
            ) {
                Text(stringResource(R.string.transaction_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.account_cancel))
            }
        },
    ) {
        DatePicker(state = pickerState)
    }
}

internal fun toPickerDate(timestamp: Long): Long {
    val local =
        Calendar.getInstance().apply {
            timeInMillis = timestamp
        }

    return Calendar
        .getInstance(TimeZone.getTimeZone("UTC"))
        .apply {
            clear()
            set(
                local.get(Calendar.YEAR),
                local.get(Calendar.MONTH),
                local.get(Calendar.DAY_OF_MONTH),
            )
        }.timeInMillis
}

internal fun fromPickerDate(
    pickerTimestamp: Long,
    originalTimestamp: Long,
): Long {
    val utc =
        Calendar
            .getInstance(TimeZone.getTimeZone("UTC"))
            .apply {
                timeInMillis = pickerTimestamp
            }

    return Calendar
        .getInstance()
        .apply {
            timeInMillis = originalTimestamp
            set(Calendar.YEAR, utc.get(Calendar.YEAR))
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.MONTH, utc.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utc.get(Calendar.DAY_OF_MONTH))
        }.timeInMillis
}
