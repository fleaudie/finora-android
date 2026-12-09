package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.repository.AccountRepository
import com.fleaudie.finora.domain.repository.CategoryRepository
import com.fleaudie.finora.domain.repository.TransactionRepository
import java.util.Currency

class SaveTransactionUseCase(
    private val repository: TransactionRepository,
    private val accountRepository: AccountRepository,
    private val categoryRepository: CategoryRepository,
) {
    suspend operator fun invoke(transaction: Transaction) {
        val note = transaction.note.trim()

        require(note.length <= MAX_NOTE_LENGTH) {
            "Transaction note must not exceed $MAX_NOTE_LENGTH characters."
        }

        val currency = Currency.getInstance(transaction.amount.currencyCode)

        require(currency.defaultFractionDigits >= 0) {
            "Currency must support monetary transactions."
        }

        validateAccount(transaction)

        when (transaction.type) {
            TransactionType.INCOME,
            TransactionType.EXPENSE,
            -> validateCategory(transaction)

            TransactionType.TRANSFER -> validateDestinationAccount(transaction)
        }

        repository.saveTransaction(
            transaction.copy(note = note),
        )
    }

    private suspend fun validateAccount(transaction: Transaction) {
        val account =
            requireNotNull(
                accountRepository.getAccount(transaction.accountId),
            ) {
                "Account does not exist."
            }

        require(!account.isArchived) {
            "Account is archived."
        }

        require(
            account.openingBalance.currencyCode ==
                transaction.amount.currencyCode,
        ) {
            "Transaction currency must match account currency."
        }
    }

    private suspend fun validateCategory(transaction: Transaction) {
        val categoryId = requireNotNull(transaction.categoryId)

        val category =
            requireNotNull(
                categoryRepository.getCategory(categoryId),
            ) {
                "Category does not exist."
            }

        require(!category.isArchived) {
            "Category is archived."
        }

        val expectedType =
            if (transaction.type == TransactionType.INCOME) {
                CategoryType.INCOME
            } else {
                CategoryType.EXPENSE
            }

        require(category.type == expectedType) {
            "Category type must match transaction type."
        }
    }

    private suspend fun validateDestinationAccount(transaction: Transaction) {
        val destinationAccountId =
            requireNotNull(transaction.destinationAccountId)

        val destinationAccount =
            requireNotNull(
                accountRepository.getAccount(destinationAccountId),
            ) {
                "Destination account does not exist."
            }

        require(!destinationAccount.isArchived) {
            "Destination account is archived."
        }

        require(
            destinationAccount.openingBalance.currencyCode ==
                transaction.amount.currencyCode,
        ) {
            "Transfer accounts must use the same currency."
        }
    }

    companion object {
        const val MAX_NOTE_LENGTH = 500
    }
}
