package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.time.Instant

internal object AnalyticsTestFixtures {
    fun transaction(
        id: String,
        type: TransactionType = TransactionType.EXPENSE,
        amount: Long = 10_000L,
        currencyCode: String = "TRY",
        categoryId: String = "category-1",
        date: String = "2026-12-10T12:00:00Z",
    ): Transaction =
        Transaction(
            id = id,
            type = type,
            amount = Money(amount, currencyCode),
            accountId = "account-1",
            categoryId =
                if (type == TransactionType.TRANSFER) {
                    null
                } else {
                    categoryId
                },
            destinationAccountId =
                if (type == TransactionType.TRANSFER) {
                    "account-2"
                } else {
                    null
                },
            occurredAt = Instant.parse(date).toEpochMilli(),
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )
}
