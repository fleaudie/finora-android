package com.fleaudie.finora.feature.transactions

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.SaveTransactionUseCase
import com.fleaudie.finora.ui.util.MoneyFormatter
import java.util.UUID

data class TransactionFormState(
    val originalTransaction: Transaction? = null,
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val accountId: String? = null,
    val categoryId: String? = null,
    val destinationAccountId: String? = null,
    val note: String = "",
    val occurredAt: Long = System.currentTimeMillis(),
    val hasValidationError: Boolean = false,
) {
    val isEditing: Boolean
        get() = originalTransaction != null
}

internal fun TransactionFormState.toTransaction(
    accounts: List<Account>,
    categories: List<Category>,
): Transaction? {
    val account =
        accounts.firstOrNull {
            it.id == accountId && !it.isArchived
        }

    val money =
        account?.let {
            MoneyFormatter.parse(
                input = amount,
                currencyCode = it.openingBalance.currencyCode,
            )
        }

    val trimmedNote = note.trim()

    val isValidAmount =
        money != null && money.amountInMinorUnits > 0

    val isValidNote =
        trimmedNote.length <= SaveTransactionUseCase.MAX_NOTE_LENGTH

    val areRelationsValid =
        account != null && hasValidRelations(accounts, categories, account)

    val isValidForm =
        isValidAmount && isValidNote && areRelationsValid

    return if (account != null && money != null && isValidForm) {
        val now = System.currentTimeMillis()

        Transaction(
            id = originalTransaction?.id ?: UUID.randomUUID().toString(),
            type = type,
            amount = money,
            accountId = account.id,
            categoryId = categoryId,
            destinationAccountId = destinationAccountId,
            note = trimmedNote,
            occurredAt = occurredAt,
            createdAt = originalTransaction?.createdAt ?: now,
            updatedAt = now,
        )
    } else {
        null
    }
}

private fun TransactionFormState.hasValidRelations(
    accounts: List<Account>,
    categories: List<Category>,
    account: Account,
): Boolean =
    when (type) {
        TransactionType.INCOME,
        TransactionType.EXPENSE,
        -> {
            val expectedType =
                if (type == TransactionType.INCOME) {
                    CategoryType.INCOME
                } else {
                    CategoryType.EXPENSE
                }

            destinationAccountId == null &&
                categories.any {
                    it.id == categoryId &&
                        !it.isArchived &&
                        it.type == expectedType
                }
        }

        TransactionType.TRANSFER ->
            categoryId == null &&
                accounts.any {
                    it.id == destinationAccountId &&
                        it.id != account.id &&
                        !it.isArchived &&
                        it.openingBalance.currencyCode ==
                        account.openingBalance.currencyCode
                }
    }

internal fun Transaction.toFormState(): TransactionFormState =
    TransactionFormState(
        originalTransaction = this,
        type = type,
        amount = MoneyFormatter.toInput(amount),
        accountId = accountId,
        categoryId = categoryId,
        destinationAccountId = destinationAccountId,
        note = note,
        occurredAt = occurredAt,
    )
