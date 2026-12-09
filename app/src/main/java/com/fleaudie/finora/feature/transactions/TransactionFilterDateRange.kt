package com.fleaudie.finora.feature.transactions

import java.util.Calendar

internal fun startOfDay(timestamp: Long): Long =
    Calendar
        .getInstance()
        .apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

internal fun startOfNextDay(timestamp: Long): Long =
    Calendar
        .getInstance()
        .apply {
            timeInMillis = startOfDay(timestamp)
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis

internal fun isValidDateRange(
    from: Long?,
    until: Long?,
): Boolean =
    from == null ||
        until == null ||
        startOfDay(from) < startOfNextDay(until)
