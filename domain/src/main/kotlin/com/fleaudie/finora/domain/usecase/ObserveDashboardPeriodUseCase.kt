package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.DashboardPeriod
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.YearMonth
import java.time.ZoneId

class ObserveDashboardPeriodUseCase(
    private val clock: Clock = Clock.systemUTC(),
    private val zoneIdProvider: () -> ZoneId = {
        ZoneId.systemDefault()
    },
) {
    operator fun invoke(): Flow<DashboardPeriod> =
        flow {
            while (true) {
                val zoneId = zoneIdProvider()
                val now = clock.instant()

                val period =
                    DashboardPeriod(
                        yearMonth = YearMonth.from(now.atZone(zoneId)),
                        zoneId = zoneId,
                    )

                emit(period)

                val remainingMillis =
                    period.endExclusive - now.toEpochMilli()

                delay(
                    remainingMillis.coerceIn(
                        1L,
                        MAX_CHECK_INTERVAL_MILLIS,
                    ),
                )
            }
        }.distinctUntilChanged()

    private companion object {
        const val MAX_CHECK_INTERVAL_MILLIS = 60_000L
    }
}
