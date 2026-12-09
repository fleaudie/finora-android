package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.math.BigInteger

class CalculateAccountBalanceUseCase {
    operator fun invoke(
        account: Account,
        transactions: List<Transaction>,
    ): Money {
        var balance =
            BigInteger.valueOf(
                account.openingBalance.amountInMinorUnits,
            )

        transactions.forEach { transaction ->
            val effect = calculateEffect(account, transaction)

            if (effect != 0L) {
                require(
                    transaction.amount.currencyCode ==
                        account.openingBalance.currencyCode,
                ) {
                    "Transaction currency must match account currency."
                }

                balance = balance.add(BigInteger.valueOf(effect))
            }
        }

        return Money(
            amountInMinorUnits = balance.longValueExact(),
            currencyCode = account.openingBalance.currencyCode,
        )
    }

    private fun calculateEffect(
        account: Account,
        transaction: Transaction,
    ): Long {
        val amount = transaction.amount.amountInMinorUnits

        return when (transaction.type) {
            TransactionType.INCOME -> {
                if (transaction.accountId == account.id) {
                    amount
                } else {
                    0L
                }
            }

            TransactionType.EXPENSE -> {
                if (transaction.accountId == account.id) {
                    -amount
                } else {
                    0L
                }
            }

            TransactionType.TRANSFER -> {
                when (account.id) {
                    transaction.accountId -> -amount
                    transaction.destinationAccountId -> amount
                    else -> 0L
                }
            }
        }
    }
}
