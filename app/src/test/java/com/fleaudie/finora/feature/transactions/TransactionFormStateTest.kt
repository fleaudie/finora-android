package com.fleaudie.finora.feature.transactions

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TransactionFormStateTest {
    private val account =
        Account(
            id = "account-1",
            name = "Main Bank",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val destination =
        account.copy(
            id = "account-2",
            name = "Cash",
            type = AccountType.CASH,
        )

    private val expenseCategory =
        Category(
            id = "category-1",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val accounts = listOf(account, destination)
    private val categories = listOf(expenseCategory)

    private val form =
        TransactionFormState(
            type = TransactionType.EXPENSE,
            amount = "250.50",
            accountId = account.id,
            categoryId = expenseCategory.id,
            occurredAt = 2000L,
        )

    @Test
    fun `valid expense form creates transaction`() {
        val transaction =
            requireNotNull(
                form.toTransaction(accounts, categories),
            )

        assertEquals(TransactionType.EXPENSE, transaction.type)
        assertEquals(Money(25_050L, "TRY"), transaction.amount)
        assertEquals(account.id, transaction.accountId)
        assertEquals(expenseCategory.id, transaction.categoryId)
        assertEquals(2000L, transaction.occurredAt)
    }

    @Test
    fun `rejects missing account`() {
        assertNull(
            form
                .copy(accountId = null)
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects invalid amount`() {
        assertNull(
            form
                .copy(amount = "invalid")
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects zero amount`() {
        assertNull(
            form
                .copy(amount = "0")
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects negative amount`() {
        assertNull(
            form
                .copy(amount = "-100")
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects excessive decimal precision`() {
        assertNull(
            form
                .copy(amount = "10.123")
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects missing category`() {
        assertNull(
            form
                .copy(categoryId = null)
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects mismatched category type`() {
        assertNull(
            form
                .copy(type = TransactionType.INCOME)
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects archived account`() {
        assertNull(
            form.toTransaction(
                accounts = listOf(account.copy(isArchived = true)),
                categories = categories,
            ),
        )
    }

    @Test
    fun `rejects archived category`() {
        assertNull(
            form.toTransaction(
                accounts = accounts,
                categories =
                    listOf(expenseCategory.copy(isArchived = true)),
            ),
        )
    }

    @Test
    fun `valid transfer creates transaction without category`() {
        val transaction =
            form
                .copy(
                    type = TransactionType.TRANSFER,
                    categoryId = null,
                    destinationAccountId = destination.id,
                ).toTransaction(accounts, categories)

        assertNotNull(transaction)
        assertEquals(destination.id, transaction?.destinationAccountId)
        assertNull(transaction?.categoryId)
    }

    @Test
    fun `rejects transfer to same account`() {
        assertNull(
            form
                .copy(
                    type = TransactionType.TRANSFER,
                    categoryId = null,
                    destinationAccountId = account.id,
                ).toTransaction(accounts, categories),
        )
    }

    @Test
    fun `rejects transfer between different currencies`() {
        val usdAccount =
            destination.copy(
                openingBalance = Money(0L, "USD"),
            )

        assertNull(
            form
                .copy(
                    type = TransactionType.TRANSFER,
                    categoryId = null,
                    destinationAccountId = usdAccount.id,
                ).toTransaction(
                    accounts = listOf(account, usdAccount),
                    categories = categories,
                ),
        )
    }

    @Test
    fun `trims transaction note`() {
        val transaction =
            form
                .copy(note = "  Weekly shopping  ")
                .toTransaction(accounts, categories)

        assertEquals("Weekly shopping", transaction?.note)
    }

    @Test
    fun `rejects note exceeding maximum length`() {
        assertNull(
            form
                .copy(note = "a".repeat(501))
                .toTransaction(accounts, categories),
        )
    }

    @Test
    fun `editing preserves transaction identity`() {
        val original =
            requireNotNull(
                form.toTransaction(accounts, categories),
            )

        val edited =
            requireNotNull(
                original
                    .toFormState()
                    .copy(amount = "500")
                    .toTransaction(accounts, categories),
            )

        assertEquals(original.id, edited.id)
        assertEquals(original.createdAt, edited.createdAt)
        assertEquals(Money(50_000L, "TRY"), edited.amount)
    }
}
