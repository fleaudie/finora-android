package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.testing.FakeBudgetRepository
import com.fleaudie.finora.testing.FakeCategoryRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.YearMonth

class SaveBudgetUseCaseTest {
    private val budgetRepository = FakeBudgetRepository()
    private val categoryRepository = FakeCategoryRepository()

    private val useCase =
        SaveBudgetUseCase(
            repository = budgetRepository,
            categoryRepository = categoryRepository,
        )

    private val expenseCategory =
        Category(
            id = "expense-category",
            name = "Groceries",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.GROCERIES,
            color = CategoryColor.GREEN,
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val incomeCategory =
        expenseCategory.copy(
            id = "income-category",
            name = "Salary",
            type = CategoryType.INCOME,
        )

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = expenseCategory.id,
            month = YearMonth.of(2026, 12),
            amount = Money(10_000L, "TRY"),
        )

    @Test
    fun `valid budget is saved`() =
        runTest {
            seedData()

            useCase(budget)

            assertEquals(
                budget,
                budgetRepository.getBudget(budget.id),
            )
            assertEquals(1, budgetRepository.saveCallCount)
        }

    @Test
    fun `updating budget preserves identity`() =
        runTest {
            seedData()

            useCase(budget)

            val updated =
                budget.copy(
                    amount = Money(20_000L, "TRY"),
                )

            useCase(updated)

            assertEquals(
                updated,
                budgetRepository.getBudget(budget.id),
            )
            assertEquals(2, budgetRepository.saveCallCount)
        }

    @Test
    fun `blank budget id is rejected`() =
        runTest {
            seedData()

            assertRejected(
                budget.copy(id = " "),
            )
        }

    @Test
    fun `blank category id is rejected`() =
        runTest {
            seedData()

            assertRejected(
                budget.copy(categoryId = " "),
            )
        }

    @Test
    fun `zero budget amount is rejected`() =
        runTest {
            seedData()

            assertRejected(
                budget.copy(amount = Money(0L, "TRY")),
            )
        }

    @Test
    fun `negative budget amount is rejected`() =
        runTest {
            seedData()

            assertRejected(
                budget.copy(amount = Money(-100L, "TRY")),
            )
        }

    @Test
    fun `missing category is rejected`() =
        runTest {
            assertRejected(budget)
        }

    @Test
    fun `income category is rejected`() =
        runTest {
            seedData()

            assertRejected(
                budget.copy(categoryId = incomeCategory.id),
            )
        }

    @Test
    fun `archived category is rejected`() =
        runTest {
            seedData()

            categoryRepository.saveCategory(
                expenseCategory.copy(isArchived = true),
            )

            assertRejected(budget)
        }

    @Test
    fun `restored expense category can be used`() =
        runTest {
            seedData()

            categoryRepository.archiveCategory(
                id = expenseCategory.id,
                updatedAt = 2000L,
            )

            categoryRepository.restoreCategory(
                id = expenseCategory.id,
                updatedAt = 3000L,
            )

            useCase(budget)

            assertEquals(
                budget,
                budgetRepository.getBudget(budget.id),
            )
        }

    @Test
    fun `repository save failure is propagated`() =
        runTest {
            seedData()

            val exception =
                IllegalStateException("Budget save failed")

            budgetRepository.saveException = exception

            val result =
                runCatching {
                    useCase(budget)
                }

            assertEquals(exception, result.exceptionOrNull())
            assertNull(budgetRepository.getBudget(budget.id))
        }

    private suspend fun seedData() {
        categoryRepository.saveCategory(expenseCategory)
        categoryRepository.saveCategory(incomeCategory)
    }

    private suspend fun assertRejected(candidate: Budget) {
        val result =
            runCatching {
                useCase(candidate)
            }

        assertTrue(
            result.exceptionOrNull() is IllegalArgumentException,
        )

        assertNull(
            budgetRepository.getBudget(candidate.id),
        )

        assertEquals(0, budgetRepository.saveCallCount)
    }
}
