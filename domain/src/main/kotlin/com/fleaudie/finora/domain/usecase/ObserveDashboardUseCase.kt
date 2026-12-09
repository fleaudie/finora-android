package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.DashboardData
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class ObserveDashboardUseCase(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val calculateAccountBalancesUseCase: CalculateAccountBalancesUseCase,
    private val calculateDashboardSummaryUseCase: CalculateDashboardSummaryUseCase,
    private val observeDashboardPeriodUseCase: ObserveDashboardPeriodUseCase,
) {
    operator fun invoke(): Flow<DashboardData> =
        combine(
            accountRepository.observeAccounts(),
            transactionRepository.observeTransactions(),
            observeDashboardPeriodUseCase(),
        ) { accounts, transactions, period ->
            val accountBalances =
                calculateAccountBalancesUseCase(
                    accounts = accounts,
                    transactions = transactions,
                )

            val summary =
                calculateDashboardSummaryUseCase(
                    accountBalances = accountBalances,
                    transactions = transactions,
                    monthStartInclusive = period.startInclusive,
                    monthEndExclusive = period.endExclusive,
                )

            DashboardData(
                period = period,
                summary = summary,
            )
        }.distinctUntilChanged()
}
