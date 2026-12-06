package com.fleaudie.finora.feature.accounts

import com.fleaudie.finora.core.model.AccountType

sealed interface AccountFormEvent {
    data class NameChanged(
        val name: String,
    ) : AccountFormEvent

    data class TypeChanged(
        val type: AccountType,
    ) : AccountFormEvent

    data class CurrencyChanged(
        val currencyCode: String,
    ) : AccountFormEvent

    data class BalanceChanged(
        val balance: String,
    ) : AccountFormEvent
}
