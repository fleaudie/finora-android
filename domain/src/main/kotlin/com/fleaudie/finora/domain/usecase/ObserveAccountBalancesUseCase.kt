package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.AccountBalance
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveAccountBalancesUseCase(
    private val accountRepository: AccountRepository,
    private val transactionRepository: TransactionRepository,
    private val calculateAccountBalancesUseCase: CalculateAccountBalancesUseCase,
) {
    operator fun invoke(): Flow<List<AccountBalance>> =
        combine(
            accountRepository.observeAccounts(),
            transactionRepository.observeTransactions(),
        ) { accounts, transactions ->
            calculateAccountBalancesUseCase(
                accounts = accounts,
                transactions = transactions,
            )
        }
}
