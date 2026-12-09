package com.fleaudie.finora.feature.accounts

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountBalance
import com.fleaudie.finora.core.model.Money

data class AccountsUiState(
    val accountBalances: List<AccountBalance> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val showArchived: Boolean = false,
    val hasError: Boolean = false,
) {
    val accounts: List<Account>
        get() = accountBalances.map { it.account }

    val visibleAccounts: List<Account>
        get() = accounts.filter { it.isArchived == showArchived }

    val activeAccounts: List<Account>
        get() = accounts.filterNot { it.isArchived }

    fun currentBalanceFor(accountId: String): Money? =
        accountBalances
            .firstOrNull { it.account.id == accountId }
            ?.currentBalance
}
