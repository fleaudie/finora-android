package com.fleaudie.finora.feature.transactions

import com.fleaudie.finora.core.model.TransactionType

sealed interface TransactionFormEvent {
    data class TypeChanged(
        val type: TransactionType,
    ) : TransactionFormEvent

    data class AmountChanged(
        val amount: String,
    ) : TransactionFormEvent

    data class AccountChanged(
        val accountId: String,
    ) : TransactionFormEvent

    data class CategoryChanged(
        val categoryId: String,
    ) : TransactionFormEvent

    data class DestinationAccountChanged(
        val accountId: String,
    ) : TransactionFormEvent

    data class NoteChanged(
        val note: String,
    ) : TransactionFormEvent

    data class DateChanged(
        val occurredAt: Long,
    ) : TransactionFormEvent
}
