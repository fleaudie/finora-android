package com.fleaudie.finora.feature.transactions

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType

data class TransactionsUiState(
    val transactions: List<Transaction> = emptyList(),
    val accounts: List<Account> = emptyList(),
    val categories: List<Category> = emptyList(),
    val filter: TransactionFilter = TransactionFilter(),
    val form: TransactionFormState? = null,
    val pendingDeletion: Transaction? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val hasError: Boolean = false,
) {
    val isBusy: Boolean
        get() = isSaving || isDeleting

    val visibleTransactions: List<Transaction>
        get() = transactions.filter(filter::matches)

    val activeAccounts: List<Account>
        get() = accounts.filterNot { it.isArchived }

    val selectedAccount: Account?
        get() = accounts.firstOrNull { it.id == form?.accountId }

    val selectedCurrencyCode: String?
        get() = selectedAccount?.openingBalance?.currencyCode

    val availableCategories: List<Category>
        get() {
            val categoryType =
                when (form?.type) {
                    TransactionType.INCOME -> CategoryType.INCOME
                    TransactionType.EXPENSE -> CategoryType.EXPENSE
                    else -> return emptyList()
                }

            return categories.filter {
                !it.isArchived && it.type == categoryType
            }
        }

    val availableDestinationAccounts: List<Account>
        get() {
            val account = selectedAccount ?: return emptyList()

            return activeAccounts.filter {
                it.id != account.id &&
                    it.openingBalance.currencyCode ==
                    account.openingBalance.currencyCode
            }
        }

    fun accountNameFor(id: String): String? = accounts.firstOrNull { it.id == id }?.name

    fun categoryNameFor(id: String): String? = categories.firstOrNull { it.id == id }?.name
}
