package com.fleaudie.finora.domain.testing

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.BackupFormat
import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.FinancialBackup
import com.fleaudie.finora.core.model.FinancialBackupData
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import java.time.YearMonth

object BackupTestFixtures {
    private const val TIMESTAMP = 1_797_000_000_000L

    val account =
        Account(
            id = "account-1",
            name = "Cash",
            type = AccountType.CASH,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = TIMESTAMP,
            updatedAt = TIMESTAMP,
        )

    val destinationAccount =
        account.copy(
            id = "account-2",
            name = "Savings",
            type = AccountType.SAVINGS,
        )

    val expenseCategory =
        Category(
            id = "category-expense",
            name = "Food",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.FOOD,
            color = CategoryColor.ORANGE,
            createdAt = TIMESTAMP,
            updatedAt = TIMESTAMP,
        )

    val incomeCategory =
        Category(
            id = "category-income",
            name = "Salary",
            type = CategoryType.INCOME,
            icon = CategoryIcon.SALARY,
            color = CategoryColor.GREEN,
            createdAt = TIMESTAMP,
            updatedAt = TIMESTAMP,
            isDefault = true,
        )

    val expense =
        Transaction(
            id = "transaction-expense",
            type = TransactionType.EXPENSE,
            amount = Money(2_500L, "TRY"),
            accountId = account.id,
            categoryId = expenseCategory.id,
            note = "Lunch",
            occurredAt = TIMESTAMP,
            createdAt = TIMESTAMP,
            updatedAt = TIMESTAMP,
        )

    val income =
        expense.copy(
            id = "transaction-income",
            type = TransactionType.INCOME,
            amount = Money(50_000L, "TRY"),
            categoryId = incomeCategory.id,
            note = "Salary",
        )

    val transfer =
        expense.copy(
            id = "transaction-transfer",
            type = TransactionType.TRANSFER,
            amount = Money(10_000L, "TRY"),
            categoryId = null,
            destinationAccountId = destinationAccount.id,
            note = "Savings transfer",
        )

    val budget =
        Budget(
            id = "budget-1",
            categoryId = expenseCategory.id,
            month = YearMonth.of(2026, 12),
            amount = Money(30_000L, "TRY"),
        )

    fun validBackup(): FinancialBackup =
        FinancialBackup(
            format = BackupFormat.IDENTIFIER,
            version = BackupFormat.CURRENT_VERSION,
            createdAt = TIMESTAMP,
            data =
                FinancialBackupData(
                    accounts = listOf(account, destinationAccount),
                    categories = listOf(expenseCategory, incomeCategory),
                    transactions = listOf(expense, income, transfer),
                    budgets = listOf(budget),
                ),
        )

    fun emptyBackup(): FinancialBackup =
        validBackup().copy(
            data =
                FinancialBackupData(
                    accounts = emptyList(),
                    categories = emptyList(),
                    transactions = emptyList(),
                    budgets = emptyList(),
                ),
        )
}
