package com.fleaudie.finora.feature.analytics.components

import androidx.annotation.StringRes
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.feature.analytics.AnalyticsDatePreset
import java.time.LocalDate

@Composable
internal fun AnalyticsDateFilters(
    period: AnalyticsPeriod,
    onSelectPeriod: (AnalyticsPeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = LocalDate.now(period.zoneId)

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnalyticsDatePreset.entries.forEach { preset ->
            val presetPeriod =
                preset.toPeriod(
                    today = today,
                    zoneId = period.zoneId,
                )

            FilterChip(
                selected = period == presetPeriod,
                onClick = {
                    onSelectPeriod(
                        preset.toPeriod(
                            today = LocalDate.now(period.zoneId),
                            zoneId = period.zoneId,
                        ),
                    )
                },
                label = {
                    Text(
                        stringResource(preset.labelRes()),
                    )
                },
            )
        }
    }
}

@StringRes
private fun AnalyticsDatePreset.labelRes(): Int =
    when (this) {
        AnalyticsDatePreset.THIS_MONTH ->
            R.string.analytics_filter_this_month

        AnalyticsDatePreset.LAST_MONTH ->
            R.string.analytics_filter_last_month

        AnalyticsDatePreset.LAST_SEVEN_DAYS ->
            R.string.analytics_filter_last_seven_days

        AnalyticsDatePreset.LAST_THIRTY_DAYS ->
            R.string.analytics_filter_last_thirty_days

        AnalyticsDatePreset.THIS_YEAR ->
            R.string.analytics_filter_this_year
    }
