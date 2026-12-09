package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.testing.FakeTransactionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeleteTransactionUseCaseTest {
    private val repository = FakeTransactionRepository()

    private val useCase = DeleteTransactionUseCase(repository)

    private val transaction =
        Transaction(
            id = "transaction-1",
            type = TransactionType.EXPENSE,
            amount = Money(25_000L, "TRY"),
            accountId = "account-1",
            categoryId = "category-1",
            occurredAt = 2000L,
            createdAt = 2000L,
            updatedAt = 2000L,
        )

    @Test
    fun `existing transaction is deleted`() =
        runTest {
            repository.saveTransaction(transaction)

            useCase(transaction.id)

            assertNull(
                repository.getTransaction(transaction.id),
            )
        }

    @Test
    fun `deletion does not affect other transactions`() =
        runTest {
            val other =
                transaction.copy(id = "transaction-2")

            repository.saveTransaction(transaction)
            repository.saveTransaction(other)

            useCase(transaction.id)

            assertNull(
                repository.getTransaction(transaction.id),
            )

            assertEquals(
                other,
                repository.getTransaction(other.id),
            )
        }

    @Test
    fun `blank transaction id is rejected`() =
        runTest {
            val result =
                runCatching {
                    useCase(" ")
                }

            assertTrue(
                result.exceptionOrNull() is IllegalArgumentException,
            )
        }

    @Test
    fun `empty transaction id is rejected`() =
        runTest {
            val result =
                runCatching {
                    useCase("")
                }

            assertTrue(
                result.exceptionOrNull() is IllegalArgumentException,
            )
        }

    @Test
    fun `deleting nonexistent transaction is safe`() =
        runTest {
            repository.saveTransaction(transaction)

            useCase("missing-transaction")

            assertEquals(
                transaction,
                repository.getTransaction(transaction.id),
            )
        }

    @Test
    fun `repository failure preserves transaction`() =
        runTest {
            repository.saveTransaction(transaction)

            repository.shouldFailWrites = true

            val result =
                runCatching {
                    useCase(transaction.id)
                }

            assertTrue(result.isFailure)

            assertEquals(
                transaction,
                repository.getTransaction(transaction.id),
            )
        }
}
