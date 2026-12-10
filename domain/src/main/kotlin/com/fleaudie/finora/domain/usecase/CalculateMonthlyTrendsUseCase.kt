package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.MonthlyTrendItem
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

class CalculateMonthlyTrendsUseCase(
    private val calculateCashFlowUseCase: CalculateCashFlowUseCase =
        CalculateCashFlowUseCase(),
) {
    operator fun invoke(
        transactions: List<Transaction>,
        currencyCode: String,
        endMonth: YearMonth,
        zoneId: ZoneId,
        monthCount: Int = DEFAULT_MONTH_COUNT,
    ): List<MonthlyTrendItem> {
        require(monthCount in 1..MAX_MONTH_COUNT) {
            "Month count must be between 1 and $MAX_MONTH_COUNT."
        }

        val startMonth =
            endMonth.minusMonths(monthCount.toLong() - 1L)

        val transactionsByMonth =
            transactions
                .filter {
                    it.amount.currencyCode == currencyCode &&
                        it.type != TransactionType.TRANSFER
                }.groupBy {
                    YearMonth.from(
                        Instant
                            .ofEpochMilli(it.occurredAt)
                            .atZone(zoneId),
                    )
                }

        return List(monthCount) { index ->
            val month = startMonth.plusMonths(index.toLong())

            MonthlyTrendItem(
                month = month,
                summary =
                    calculateCashFlowUseCase(
                        currencyCode = currencyCode,
                        transactions =
                            transactionsByMonth[month].orEmpty(),
                    ),
            )
        }
    }

    private companion object {
        const val DEFAULT_MONTH_COUNT = 6
        const val MAX_MONTH_COUNT = 12
    }
}
