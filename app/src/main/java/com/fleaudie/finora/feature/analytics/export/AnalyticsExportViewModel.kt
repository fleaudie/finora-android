package com.fleaudie.finora.feature.analytics.export

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.CurrencyAnalytics
import com.fleaudie.finora.domain.usecase.GenerateAnalyticsCsvUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class AnalyticsExportViewModel
    internal constructor(
        private val generateAnalyticsCsvUseCase: GenerateAnalyticsCsvUseCase,
        private val writeFile: suspend (String, String) -> Unit,
        private val computationDispatcher: CoroutineDispatcher,
        private val logFailure: (Exception) -> Unit,
    ) : ViewModel() {
        @Inject
        constructor(
            generateAnalyticsCsvUseCase: GenerateAnalyticsCsvUseCase,
            fileWriter: AnalyticsCsvFileWriter,
        ) : this(
            generateAnalyticsCsvUseCase = generateAnalyticsCsvUseCase,
            writeFile = { destination, content ->
                fileWriter.write(
                    uri = Uri.parse(destination),
                    content = content,
                )
            },
            computationDispatcher = Dispatchers.Default,
            logFailure = { exception ->
                Log.e(
                    TAG,
                    "CSV export failed: ${exception.javaClass.simpleName}",
                )
            },
        )

        private val _exportState =
            MutableStateFlow<AnalyticsExportState>(
                AnalyticsExportState.Idle,
            )

        val exportState = _exportState.asStateFlow()

        private var pendingReport: PendingReport? = null

        fun prepareExport(
            period: AnalyticsPeriod,
            analytics: CurrencyAnalytics,
        ): String? {
            if (
                _exportState.value ==
                AnalyticsExportState.Exporting
            ) {
                return null
            }

            pendingReport =
                PendingReport(
                    period = period,
                    analytics = analytics,
                )

            return AnalyticsExportFileName.create(
                period = period,
                currencyCode = analytics.currencyCode,
            )
        }

        fun export(destination: String) {
            val report = pendingReport ?: return

            pendingReport = null

            _exportState.value =
                AnalyticsExportState.Exporting

            viewModelScope.launch {
                try {
                    val content =
                        withContext(computationDispatcher) {
                            generateAnalyticsCsvUseCase(
                                period = report.period,
                                analytics = report.analytics,
                            )
                        }

                    writeFile(destination, content)

                    _exportState.value =
                        AnalyticsExportState.Success
                } catch (exception: IOException) {
                    handleExportFailure(exception)
                } catch (exception: SecurityException) {
                    handleExportFailure(exception)
                } catch (exception: IllegalArgumentException) {
                    handleExportFailure(exception)
                }
            }
        }

        private fun handleExportFailure(exception: Exception) {
            logFailure(exception)

            _exportState.value =
                AnalyticsExportState.Error
        }

        fun cancelExport() {
            pendingReport = null
        }

        fun dismissResult() {
            if (
                _exportState.value !=
                AnalyticsExportState.Exporting
            ) {
                _exportState.value =
                    AnalyticsExportState.Idle
            }
        }

        private data class PendingReport(
            val period: AnalyticsPeriod,
            val analytics: CurrencyAnalytics,
        )

        private companion object {
            const val TAG = "AnalyticsExport"
        }
    }
