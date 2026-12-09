package com.fleaudie.finora.feature.transactions

import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType

data class TransactionFilter(
    val type: TransactionType? = null,
    val accountId: String? = null,
    val categoryId: String? = null,
    val fromInclusive: Long? = null,
    val untilExclusive: Long? = null,
) {
    val isActive: Boolean
        get() = this != TransactionFilter()

    init {
        require(
            fromInclusive == null ||
                untilExclusive == null ||
                fromInclusive < untilExclusive,
        ) {
            "Invalid transaction date range."
        }
    }

    fun matches(transaction: Transaction): Boolean =
        (type == null || transaction.type == type) &&
            matchesAccount(transaction) &&
            (categoryId == null || transaction.categoryId == categoryId) &&
            (fromInclusive == null || transaction.occurredAt >= fromInclusive) &&
            (untilExclusive == null || transaction.occurredAt < untilExclusive)

    private fun matchesAccount(transaction: Transaction): Boolean =
        accountId == null ||
            transaction.accountId == accountId ||
            transaction.destinationAccountId == accountId
}
