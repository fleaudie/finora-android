package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.DashboardPeriod
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveDashboardPeriodUseCaseTest {
    @Test
    fun `emits current month on collection`() =
        runTest {
            val useCase =
                ObserveDashboardPeriodUseCase(
                    clock =
                        Clock.fixed(
                            Instant.parse("2026-12-09T12:00:00Z"),
                            ZoneOffset.UTC,
                        ),
                    zoneIdProvider = { ZoneOffset.UTC },
                )

            val observed = mutableListOf<DashboardPeriod>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { observed.add(it) }
            }

            runCurrent()

            assertEquals(1, observed.size)
            assertEquals(
                YearMonth.of(2026, 12),
                observed.single().yearMonth,
            )
        }

    @Test
    fun `automatically emits new month at midnight`() =
        runTest {
            val clock =
                SchedulerClock(
                    start = Instant.parse("2026-12-31T23:59:59Z"),
                    scheduler = testScheduler,
                )

            val useCase =
                ObserveDashboardPeriodUseCase(
                    clock = clock,
                    zoneIdProvider = { ZoneOffset.UTC },
                )

            val observed = mutableListOf<DashboardPeriod>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { observed.add(it) }
            }

            runCurrent()

            assertEquals(
                YearMonth.of(2026, 12),
                observed.single().yearMonth,
            )

            advanceTimeBy(1_000L)
            runCurrent()

            assertEquals(
                listOf(
                    YearMonth.of(2026, 12),
                    YearMonth.of(2027, 1),
                ),
                observed.map { it.yearMonth },
            )
        }

    @Test
    fun `does not emit duplicate periods within same month`() =
        runTest {
            val clock =
                SchedulerClock(
                    start = Instant.parse("2026-12-09T12:00:00Z"),
                    scheduler = testScheduler,
                )

            val useCase =
                ObserveDashboardPeriodUseCase(
                    clock = clock,
                    zoneIdProvider = { ZoneOffset.UTC },
                )

            val observed = mutableListOf<DashboardPeriod>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { observed.add(it) }
            }

            runCurrent()

            advanceTimeBy(180_000L)
            runCurrent()

            assertEquals(1, observed.size)
        }

    @Test
    fun `detects timezone change without restarting observation`() =
        runTest {
            val clock =
                SchedulerClock(
                    start = Instant.parse("2026-12-31T22:00:00Z"),
                    scheduler = testScheduler,
                )

            var zoneId: ZoneId = ZoneOffset.UTC

            val useCase =
                ObserveDashboardPeriodUseCase(
                    clock = clock,
                    zoneIdProvider = { zoneId },
                )

            val observed = mutableListOf<DashboardPeriod>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase().collect { observed.add(it) }
            }

            runCurrent()

            zoneId = ZoneId.of("Europe/Istanbul")

            advanceTimeBy(60_000L)
            runCurrent()

            assertEquals(2, observed.size)

            assertEquals(
                YearMonth.of(2027, 1),
                observed.last().yearMonth,
            )

            assertEquals(
                ZoneId.of("Europe/Istanbul"),
                observed.last().zoneId,
            )
        }

    private class SchedulerClock(
        private val start: Instant,
        private val scheduler: TestCoroutineScheduler,
        private val zoneId: ZoneId = ZoneOffset.UTC,
    ) : Clock() {
        override fun getZone(): ZoneId = zoneId

        override fun withZone(zone: ZoneId): Clock =
            SchedulerClock(
                start = start,
                scheduler = scheduler,
                zoneId = zone,
            )

        override fun instant(): Instant = start.plusMillis(scheduler.currentTime)
    }
}
