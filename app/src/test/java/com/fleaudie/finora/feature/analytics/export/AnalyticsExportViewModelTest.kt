package com.fleaudie.finora.feature.analytics.export

import androidx.lifecycle.viewModelScope
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.CurrencyAnalytics
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.CalculateAnalyticsUseCase
import com.fleaudie.finora.domain.usecase.GenerateAnalyticsCsvUseCase
import com.fleaudie.finora.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsExportViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val generateCsv = GenerateAnalyticsCsvUseCase()

    private val period =
        AnalyticsPeriod.forMonth(
            yearMonth = YearMonth.of(2026, 12),
            zoneId = ZoneOffset.UTC,
        )

    private val analytics = createAnalytics("TRY")

    private val writtenFiles =
        mutableListOf<Pair<String, String>>()

    private val failures = mutableListOf<Exception>()

    private lateinit var viewModel: AnalyticsExportViewModel

    @After
    fun tearDown() {
        if (::viewModel.isInitialized) {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun `initial export state is idle`() {
        viewModel = createViewModel()

        assertEquals(
            AnalyticsExportState.Idle,
            viewModel.exportState.value,
        )
    }

    @Test
    fun `prepare export returns correct filename`() {
        viewModel = createViewModel()

        val fileName =
            viewModel.prepareExport(
                period = period,
                analytics = analytics,
            )

        assertEquals(
            "finora-report-2026-12-01_2026-12-31_TRY.csv",
            fileName,
        )
    }

    @Test
    fun `prepare export does not write file`() {
        viewModel = createViewModel()

        prepareReport()

        assertTrue(writtenFiles.isEmpty())

        assertEquals(
            AnalyticsExportState.Idle,
            viewModel.exportState.value,
        )
    }

    @Test
    fun `successful export writes correct report`() =
        runTest {
            viewModel = createViewModel()

            prepareReport()
            viewModel.export(DESTINATION)

            runCurrent()

            assertEquals(
                AnalyticsExportState.Success,
                viewModel.exportState.value,
            )

            assertEquals(
                listOf(
                    DESTINATION to
                        generateCsv(period, analytics),
                ),
                writtenFiles,
            )

            assertTrue(failures.isEmpty())
        }

    @Test
    fun `export remains exporting while write is suspended`() =
        runTest {
            val writeGate = CompletableDeferred<Unit>()

            viewModel =
                createViewModel(
                    writer = { _, _ ->
                        writeGate.await()
                    },
                )

            prepareReport()
            viewModel.export(DESTINATION)

            runCurrent()

            assertEquals(
                AnalyticsExportState.Exporting,
                viewModel.exportState.value,
            )

            writeGate.complete(Unit)
            runCurrent()

            assertEquals(
                AnalyticsExportState.Success,
                viewModel.exportState.value,
            )
        }

    @Test
    fun `new export cannot be prepared while exporting`() =
        runTest {
            val writeGate = CompletableDeferred<Unit>()

            viewModel =
                createViewModel(
                    writer = { _, _ ->
                        writeGate.await()
                    },
                )

            prepareReport()
            viewModel.export(DESTINATION)

            runCurrent()

            assertNull(
                viewModel.prepareExport(
                    period = period,
                    analytics = analytics,
                ),
            )

            writeGate.complete(Unit)
            runCurrent()
        }

    @Test
    fun `export without pending report does nothing`() =
        runTest {
            viewModel = createViewModel()

            viewModel.export(DESTINATION)
            runCurrent()

            assertTrue(writtenFiles.isEmpty())

            assertEquals(
                AnalyticsExportState.Idle,
                viewModel.exportState.value,
            )
        }

    @Test
    fun `cancel export clears pending report`() =
        runTest {
            viewModel = createViewModel()

            prepareReport()
            viewModel.cancelExport()
            viewModel.export(DESTINATION)

            runCurrent()

            assertTrue(writtenFiles.isEmpty())

            assertEquals(
                AnalyticsExportState.Idle,
                viewModel.exportState.value,
            )
        }

    @Test
    fun `export can be prepared again after cancellation`() =
        runTest {
            viewModel = createViewModel()

            prepareReport()
            viewModel.cancelExport()

            assertNotNull(
                viewModel.prepareExport(
                    period = period,
                    analytics = analytics,
                ),
            )

            viewModel.export(DESTINATION)
            runCurrent()

            assertEquals(1, writtenFiles.size)

            assertEquals(
                AnalyticsExportState.Success,
                viewModel.exportState.value,
            )
        }

    @Test
    fun `io failure produces error state`() =
        runTest {
            val failure = IOException("Write failed")

            viewModel =
                createViewModel(
                    writer = { _, _ ->
                        throw failure
                    },
                )

            prepareReport()
            viewModel.export(DESTINATION)

            runCurrent()

            assertEquals(
                AnalyticsExportState.Error,
                viewModel.exportState.value,
            )

            assertEquals(
                listOf(failure),
                failures,
            )
        }

    @Test
    fun `security failure produces error state`() =
        runTest {
            val failure =
                SecurityException("Permission denied")

            viewModel =
                createViewModel(
                    writer = { _, _ ->
                        throw failure
                    },
                )

            prepareReport()
            viewModel.export(DESTINATION)

            runCurrent()

            assertEquals(
                AnalyticsExportState.Error,
                viewModel.exportState.value,
            )

            assertEquals(
                listOf(failure),
                failures,
            )
        }

    @Test
    fun `invalid destination produces error state`() =
        runTest {
            val failure =
                IllegalArgumentException("Invalid destination")

            viewModel =
                createViewModel(
                    writer = { _, _ ->
                        throw failure
                    },
                )

            prepareReport()
            viewModel.export(DESTINATION)

            runCurrent()

            assertEquals(
                AnalyticsExportState.Error,
                viewModel.exportState.value,
            )

            assertEquals(
                listOf(failure),
                failures,
            )
        }

    @Test
    fun `dismiss success returns to idle`() =
        runTest {
            viewModel = createViewModel()

            prepareReport()
            viewModel.export(DESTINATION)
            runCurrent()

            viewModel.dismissResult()

            assertEquals(
                AnalyticsExportState.Idle,
                viewModel.exportState.value,
            )
        }

    @Test
    fun `dismiss error returns to idle`() =
        runTest {
            viewModel =
                createViewModel(
                    writer = { _, _ ->
                        throw IOException("Write failed")
                    },
                )

            prepareReport()
            viewModel.export(DESTINATION)
            runCurrent()

            viewModel.dismissResult()

            assertEquals(
                AnalyticsExportState.Idle,
                viewModel.exportState.value,
            )
        }

    @Test
    fun `dismiss does not interrupt active export`() =
        runTest {
            val writeGate = CompletableDeferred<Unit>()

            viewModel =
                createViewModel(
                    writer = { _, _ ->
                        writeGate.await()
                    },
                )

            prepareReport()
            viewModel.export(DESTINATION)
            runCurrent()

            viewModel.dismissResult()

            assertEquals(
                AnalyticsExportState.Exporting,
                viewModel.exportState.value,
            )

            writeGate.complete(Unit)
            runCurrent()
        }

    @Test
    fun `export uses prepared currency snapshot`() =
        runTest {
            viewModel = createViewModel()

            val usdAnalytics = createAnalytics("USD")

            viewModel.prepareExport(
                period = period,
                analytics = usdAnalytics,
            )

            viewModel.export(DESTINATION)
            runCurrent()

            assertEquals(
                generateCsv(period, usdAnalytics),
                writtenFiles.single().second,
            )
        }

    @Test
    fun `pending report cannot be exported twice`() =
        runTest {
            viewModel = createViewModel()

            prepareReport()

            viewModel.export(DESTINATION)
            viewModel.export(DESTINATION)

            runCurrent()

            assertEquals(1, writtenFiles.size)
        }

    private fun prepareReport() {
        viewModel.prepareExport(
            period = period,
            analytics = analytics,
        )
    }

    private fun createViewModel(
        writer: suspend (String, String) -> Unit =
            { destination, content ->
                writtenFiles.add(destination to content)
            },
    ): AnalyticsExportViewModel =
        AnalyticsExportViewModel(
            generateAnalyticsCsvUseCase = generateCsv,
            writeFile = writer,
            computationDispatcher = mainDispatcherRule.dispatcher,
            logFailure = { exception ->
                failures.add(exception)
            },
        )

    private fun createAnalytics(currencyCode: String): CurrencyAnalytics {
        val timestamp =
            Instant
                .parse("2026-12-10T12:00:00Z")
                .toEpochMilli()

        val transaction =
            Transaction(
                id = "transaction-1",
                type = TransactionType.INCOME,
                amount = Money(100_000L, currencyCode),
                accountId = "account-1",
                categoryId = "category-1",
                occurredAt = timestamp,
                createdAt = timestamp,
                updatedAt = timestamp,
            )

        return CalculateAnalyticsUseCase()(
            transactions = listOf(transaction),
            categories = emptyList(),
            period = period,
        ).currencyAnalytics.single()
    }

    private companion object {
        const val DESTINATION =
            "content://finora-test/reports/report.csv"
    }
}
