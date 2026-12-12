package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.BackupFormat
import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.util.Currency

class ValidateBackupUseCase {
    operator fun invoke(backup: FinancialBackup) {
        validateMetadata(backup)
        validateUniqueIds(backup.data)

        val accounts = backup.data.accounts.associateBy { it.id }
        val categories = backup.data.categories.associateBy { it.id }

        backup.data.accounts.forEach { account ->
            validateCurrency(account.openingBalance.currencyCode)
        }

        backup.data.transactions.forEach { transaction ->
            validateTransaction(transaction, accounts, categories)
        }

        backup.data.budgets.forEach { budget ->
            validateBudget(budget, categories)
        }

        validateUniqueBudgets(backup.data.budgets)
        validateBalances(backup.data)
    }

    private fun validateBalances(data: FinancialBackupData) {
        val history = mutableMapOf<String, MutableList<Transaction>>()
        data.transactions.forEach { transaction ->
            history.getOrPut(transaction.accountId) { mutableListOf() }.add(transaction)
            transaction.destinationAccountId?.let { destination ->
                history.getOrPut(destination) { mutableListOf() }.add(transaction)
            }
        }

        val calculateBalance = CalculateAccountBalanceUseCase()
        data.accounts.forEach { account ->
            try {
                calculateBalance(account, history[account.id].orEmpty())
            } catch (exception: ArithmeticException) {
                throw IllegalArgumentException("Backup account balance exceeds supported range.", exception)
            }
        }
    }

    private fun validateMetadata(backup: FinancialBackup) {
        require(backup.format == BackupFormat.IDENTIFIER) {
            "Invalid backup format."
        }

        require(backup.version == BackupFormat.CURRENT_VERSION) {
            "Unsupported backup version."
        }

        require(backup.createdAt >= 0) {
            "Invalid backup creation time."
        }
    }

    private fun validateUniqueIds(data: FinancialBackupData) {
        requireUniqueIds(data.accounts.map { it.id }, "account")
        requireUniqueIds(data.categories.map { it.id }, "category")
        requireUniqueIds(data.transactions.map { it.id }, "transaction")
        requireUniqueIds(data.budgets.map { it.id }, "budget")
    }

    private fun requireUniqueIds(
        ids: List<String>,
        entityName: String,
    ) {
        require(ids.size == ids.toSet().size) {
            "Duplicate $entityName IDs."
        }
    }

    private fun validateTransaction(
        transaction: Transaction,
        accounts: Map<String, Account>,
        categories: Map<String, Category>,
    ) {
        validateCurrency(transaction.amount.currencyCode)

        require(
            transaction.note.length <= SaveTransactionUseCase.MAX_NOTE_LENGTH,
        ) {
            "Transaction note exceeds maximum length."
        }

        validateTransactionAccount(
            accountId = transaction.accountId,
            currencyCode = transaction.amount.currencyCode,
            accounts = accounts,
        )

        when (transaction.type) {
            TransactionType.INCOME,
            TransactionType.EXPENSE,
            -> validateTransactionCategory(transaction, categories)

            TransactionType.TRANSFER ->
                validateTransactionAccount(
                    accountId = requireNotNull(transaction.destinationAccountId),
                    currencyCode = transaction.amount.currencyCode,
                    accounts = accounts,
                )
        }
    }

    private fun validateTransactionAccount(
        accountId: String,
        currencyCode: String,
        accounts: Map<String, Account>,
    ) {
        val account =
            requireNotNull(accounts[accountId]) {
                "Transaction account does not exist."
            }

        require(account.openingBalance.currencyCode == currencyCode) {
            "Transaction currency does not match account currency."
        }
    }

    private fun validateTransactionCategory(
        transaction: Transaction,
        categories: Map<String, Category>,
    ) {
        val category =
            requireNotNull(categories[transaction.categoryId]) {
                "Transaction category does not exist."
            }

        val expectedType =
            if (transaction.type == TransactionType.INCOME) {
                CategoryType.INCOME
            } else {
                CategoryType.EXPENSE
            }

        require(category.type == expectedType) {
            "Transaction category type does not match transaction type."
        }
    }

    private fun validateBudget(
        budget: Budget,
        categories: Map<String, Category>,
    ) {
        require(budget.id.isNotBlank()) {
            "Budget ID must not be blank."
        }

        require(budget.amount.amountInMinorUnits > 0) {
            "Budget amount must be positive."
        }

        validateCurrency(budget.amount.currencyCode)

        val category =
            requireNotNull(categories[budget.categoryId]) {
                "Budget category does not exist."
            }

        require(category.type == CategoryType.EXPENSE) {
            "Budget category must be an expense category."
        }
    }

    private fun validateUniqueBudgets(budgets: List<Budget>) {
        val keys =
            budgets.map { budget ->
                Triple(
                    budget.categoryId,
                    budget.month,
                    budget.amount.currencyCode,
                )
            }

        require(keys.size == keys.toSet().size) {
            "Duplicate budget category, month and currency combination."
        }
    }

    private fun validateCurrency(currencyCode: String) {
        val currency = Currency.getInstance(currencyCode)

        require(currency.defaultFractionDigits >= 0) {
            "Currency must support monetary transactions."
        }
    }
}
