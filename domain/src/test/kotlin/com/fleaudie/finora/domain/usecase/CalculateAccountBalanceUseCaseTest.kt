package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Account
import com.fleaudie.finora.core.model.AccountType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateAccountBalanceUseCaseTest {
    private val useCase = CalculateAccountBalanceUseCase()

    private val account =
        Account(
            id = "account-1",
            name = "Main Account",
            type = AccountType.BANK_ACCOUNT,
            openingBalance = Money(100_000L, "TRY"),
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )

    private val income =
        Transaction(
            id = "transaction-1",
            type = TransactionType.INCOME,
            amount = Money(50_000L, "TRY"),
            accountId = account.id,
            categoryId = "category-1",
            occurredAt = 1_000L,
            createdAt = 1_000L,
            updatedAt = 1_000L,
        )

    private val expense =
        income.copy(
            id = "transaction-2",
            type = TransactionType.EXPENSE,
            amount = Money(20_000L, "TRY"),
            categoryId = "category-2",
        )

    private val outgoingTransfer =
        income.copy(
            id = "transaction-3",
            type = TransactionType.TRANSFER,
            amount = Money(30_000L, "TRY"),
            categoryId = null,
            destinationAccountId = "account-2",
        )

    private val incomingTransfer =
        outgoingTransfer.copy(
            id = "transaction-4",
            amount = Money(10_000L, "TRY"),
            accountId = "account-2",
            destinationAccountId = account.id,
        )

    @Test
    fun `returns opening balance without transactions`() {
        assertEquals(
            account.openingBalance,
            useCase(account, emptyList()),
        )
    }

    @Test
    fun `income increases balance`() {
        assertEquals(
            Money(150_000L, "TRY"),
            useCase(account, listOf(income)),
        )
    }

    @Test
    fun `expense decreases balance`() {
        assertEquals(
            Money(80_000L, "TRY"),
            useCase(account, listOf(expense)),
        )
    }

    @Test
    fun `outgoing transfer decreases balance`() {
        assertEquals(
            Money(70_000L, "TRY"),
            useCase(account, listOf(outgoingTransfer)),
        )
    }

    @Test
    fun `incoming transfer increases balance`() {
        assertEquals(
            Money(110_000L, "TRY"),
            useCase(account, listOf(incomingTransfer)),
        )
    }

    @Test
    fun `calculates balance with mixed transactions`() {
        assertEquals(
            Money(110_000L, "TRY"),
            useCase(
                account,
                listOf(
                    income,
                    expense,
                    outgoingTransfer,
                    incomingTransfer,
                ),
            ),
        )
    }

    @Test
    fun `ignores transactions from unrelated accounts`() {
        val unrelated =
            income.copy(accountId = "account-3")

        assertEquals(
            account.openingBalance,
            useCase(account, listOf(unrelated)),
        )
    }

    @Test
    fun `supports negative account balance`() {
        val largeExpense =
            expense.copy(amount = Money(150_000L, "TRY"))

        assertEquals(
            Money(-50_000L, "TRY"),
            useCase(account, listOf(largeExpense)),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects mismatched transaction currency`() {
        val invalidIncome =
            income.copy(amount = Money(50_000L, "USD"))

        useCase(account, listOf(invalidIncome))
    }

    @Test(expected = ArithmeticException::class)
    fun `rejects balance overflow`() {
        val largeAccount =
            account.copy(
                openingBalance = Money(Long.MAX_VALUE, "TRY"),
            )

        useCase(largeAccount, listOf(income))
    }

    @Test
    fun `editing transaction recalculates balance`() {
        val editedIncome =
            income.copy(amount = Money(70_000L, "TRY"))

        assertEquals(
            Money(170_000L, "TRY"),
            useCase(account, listOf(editedIncome)),
        )
    }

    @Test
    fun `deleting transaction recalculates balance`() {
        val transactions = listOf(income, expense)

        assertEquals(
            Money(80_000L, "TRY"),
            useCase(
                account,
                transactions.filterNot { it.id == income.id },
            ),
        )
    }
}
