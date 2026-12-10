package com.fleaudie.finora.feature.analytics.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fleaudie.finora.R
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.CurrencyAnalytics
import com.fleaudie.finora.feature.analytics.export.AnalyticsExportState
import com.fleaudie.finora.feature.analytics.export.AnalyticsExportViewModel

@Composable
internal fun AnalyticsExportButton(
    period: AnalyticsPeriod,
    analytics: CurrencyAnalytics,
    modifier: Modifier = Modifier,
    viewModel: AnalyticsExportViewModel = hiltViewModel(),
) {
    val exportState by
        viewModel.exportState.collectAsStateWithLifecycle()

    val launcher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.CreateDocument(
                    "text/csv",
                ),
        ) { uri ->
            if (uri != null) {
                viewModel.export(uri.toString())
            } else {
                viewModel.cancelExport()
            }
        }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled =
                exportState != AnalyticsExportState.Exporting,
            onClick = {
                viewModel
                    .prepareExport(
                        period = period,
                        analytics = analytics,
                    )?.let { fileName ->
                        launcher.launch(fileName)
                    }
            },
        ) {
            Text(
                stringResource(
                    R.string.analytics_export_csv,
                ),
            )
        }

        AnalyticsExportFeedback(
            state = exportState,
            onDismiss = viewModel::dismissResult,
        )
    }
}

@Composable
private fun AnalyticsExportFeedback(
    state: AnalyticsExportState,
    onDismiss: () -> Unit,
) {
    when (state) {
        AnalyticsExportState.Idle -> Unit

        AnalyticsExportState.Exporting -> {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
            )
        }

        AnalyticsExportState.Success -> {
            AnalyticsExportResult(
                message =
                    stringResource(
                        R.string.analytics_export_success,
                    ),
                isError = false,
                onDismiss = onDismiss,
            )
        }

        AnalyticsExportState.Error -> {
            AnalyticsExportResult(
                message =
                    stringResource(
                        R.string.analytics_export_error,
                    ),
                isError = true,
                onDismiss = onDismiss,
            )
        }
    }
}
