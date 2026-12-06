package com.fleaudie.finora.feature.accounts

import com.fleaudie.finora.core.model.Account

data class AccountsUiState(
    val accounts: List<Account> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val showArchived: Boolean = false,
    val hasError: Boolean = false,
) {
    val visibleAccounts: List<Account>
        get() = accounts.filter { it.isArchived == showArchived }

    val activeAccounts: List<Account>
        get() = accounts.filterNot { it.isArchived }
}
