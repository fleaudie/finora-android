package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.testing.FakeBudgetRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.YearMonth

class DeleteBudgetUseCaseTest {
    private val budget =
        Budget(
            id = "budget-1",
            categoryId = "food",
            month = YearMonth.of(2026, 12),
            amount = Money(10_000L, "TRY"),
        )

    private val repository =
        FakeBudgetRepository(
            initialBudgets = listOf(budget),
        )

    private val useCase = DeleteBudgetUseCase(repository)

    @Test
    fun `existing budget is deleted`() =
        runTest {
            useCase(budget.id)

            assertNull(repository.getBudget(budget.id))
            assertEquals(1, repository.deleteCallCount)
        }

    @Test
    fun `deleting unknown budget is safe`() =
        runTest {
            useCase("unknown-budget")

            assertNotNull(repository.getBudget(budget.id))
            assertEquals(1, repository.deleteCallCount)
        }

    @Test
    fun `blank budget id is rejected`() =
        runTest {
            val result =
                runCatching {
                    useCase(" ")
                }

            assertThrows(IllegalArgumentException::class.java) {
                result.getOrThrow()
            }

            assertEquals(0, repository.deleteCallCount)
            assertNotNull(repository.getBudget(budget.id))
        }

    @Test
    fun `deleting budget preserves other budgets`() =
        runTest {
            val otherBudget =
                budget.copy(
                    id = "budget-2",
                    categoryId = "transport",
                )

            repository.setBudgets(
                listOf(budget, otherBudget),
            )

            useCase(budget.id)

            assertNull(repository.getBudget(budget.id))
            assertEquals(
                otherBudget,
                repository.getBudget(otherBudget.id),
            )
        }

    @Test
    fun `repository deletion failure is propagated`() =
        runTest {
            val exception =
                IllegalStateException("Deletion failed")

            repository.deleteException = exception

            val result =
                runCatching {
                    useCase(budget.id)
                }

            assertEquals(exception, result.exceptionOrNull())
            assertNotNull(repository.getBudget(budget.id))
        }
}
