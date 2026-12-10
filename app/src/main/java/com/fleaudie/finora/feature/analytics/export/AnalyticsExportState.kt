package com.fleaudie.finora.feature.analytics.export

sealed interface AnalyticsExportState {
    data object Idle : AnalyticsExportState

    data object Exporting : AnalyticsExportState

    data object Success : AnalyticsExportState

    data object Error : AnalyticsExportState
}
