package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountBalance
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction

class CalculateAccountBalancesUseCase(
    private val calculateAccountBalanceUseCase: CalculateAccountBalanceUseCase,
) {
    operator fun invoke(
        accounts: List<Account>,
        transactions: List<Transaction>,
    ): List<AccountBalance> {
        val transactionsByAccount =
            mutableMapOf<String, MutableList<Transaction>>()

        transactions.forEach { transaction ->
            transactionsByAccount
                .getOrPut(transaction.accountId) { mutableListOf() }
                .add(transaction)

            transaction.destinationAccountId?.let { destinationId ->
                transactionsByAccount
                    .getOrPut(destinationId) { mutableListOf() }
                    .add(transaction)
            }
        }

        return accounts.map { account ->
            AccountBalance(
                account = account,
                currentBalance =
                    calculateBalanceSafely(
                        account = account,
                        transactions =
                            transactionsByAccount[account.id].orEmpty(),
                    ),
            )
        }
    }

    private fun calculateBalanceSafely(
        account: Account,
        transactions: List<Transaction>,
    ): Money? =
        try {
            calculateAccountBalanceUseCase(
                account = account,
                transactions = transactions,
            )
        } catch (_: ArithmeticException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
}
