package com.fleaudie.finora.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.YearMonth

@RunWith(AndroidJUnit4::class)
class BudgetRepositoryTest {
    private lateinit var database: FinoraDatabase
    private lateinit var repository: BudgetRepositoryImpl

    private val month = YearMonth.of(2026, 12)

    private val category =
        CategoryEntity(
            id = "food",
            name = "Groceries",
            type = "EXPENSE",
            icon = "groceries",
            color = "#4CAF50",
            createdAt = 1000L,
            updatedAt = 1000L,
        )

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = category.id,
            month = month,
            amount = Money(10_000L, "TRY"),
        )

    @Before
    fun setUp() {
        database =
            Room
                .inMemoryDatabaseBuilder(
                    InstrumentationRegistry
                        .getInstrumentation()
                        .targetContext,
                    FinoraDatabase::class.java,
                ).build()

        repository =
            BudgetRepositoryImpl(
                database = database,
                budgetDao = database.budgetDao(),
            )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun savesAndRetrievesBudget() =
        runTest {
            seedCategory()

            repository.saveBudget(budget)

            assertEquals(
                budget,
                repository.getBudget(budget.id),
            )
        }

    @Test
    fun updatesExistingBudget() =
        runTest {
            seedCategory()

            repository.saveBudget(budget)

            val updated =
                budget.copy(
                    amount = Money(20_000L, "TRY"),
                )

            repository.saveBudget(updated)

            assertEquals(
                updated,
                repository.getBudget(budget.id),
            )

            assertEquals(
                1,
                repository.observeBudgetsByMonth(month).first().size,
            )
        }

    @Test
    fun deletesExistingBudget() =
        runTest {
            seedCategory()

            repository.saveBudget(budget)
            repository.deleteBudget(budget.id)

            assertNull(repository.getBudget(budget.id))

            assertTrue(
                repository.observeBudgetsByMonth(month).first().isEmpty(),
            )
        }

    @Test
    fun deletingUnknownBudgetIsSafe() =
        runTest {
            seedCategory()

            repository.saveBudget(budget)
            repository.deleteBudget("unknown")

            assertNotNull(repository.getBudget(budget.id))
        }

    @Test
    fun rejectsDuplicateBudget() =
        runTest {
            seedCategory()

            repository.saveBudget(budget)

            assertRejected(
                budget.copy(id = "duplicate-budget"),
            )

            assertEquals(
                listOf(budget),
                repository.observeBudgetsByMonth(month).first(),
            )
        }

    @Test
    fun allowsSameCategoryInDifferentMonths() =
        runTest {
            seedCategory()

            val nextBudget =
                budget.copy(
                    id = "next-budget",
                    month = month.plusMonths(1),
                )

            repository.saveBudget(budget)
            repository.saveBudget(nextBudget)

            assertEquals(
                listOf(budget),
                repository.observeBudgetsByMonth(month).first(),
            )

            assertEquals(
                listOf(nextBudget),
                repository
                    .observeBudgetsByMonth(month.plusMonths(1))
                    .first(),
            )
        }

    @Test
    fun allowsSameCategoryWithDifferentCurrencies() =
        runTest {
            seedCategory()

            val usdBudget =
                budget.copy(
                    id = "usd-budget",
                    amount = Money(20_000L, "USD"),
                )

            repository.saveBudget(budget)
            repository.saveBudget(usdBudget)

            val result =
                repository
                    .observeBudgetsByMonth(month)
                    .first()
                    .toSet()

            assertEquals(
                setOf(budget, usdBudget),
                result,
            )
        }

    @Test
    fun allowsDifferentCategoriesInSameMonth() =
        runTest {
            seedCategory()

            val transportCategory =
                category.copy(
                    id = "transport",
                    name = "Transport",
                )

            database.categoryDao().upsertCategory(transportCategory)

            val transportBudget =
                budget.copy(
                    id = "transport-budget",
                    categoryId = transportCategory.id,
                )

            repository.saveBudget(budget)
            repository.saveBudget(transportBudget)

            assertEquals(
                2,
                repository.observeBudgetsByMonth(month).first().size,
            )
        }

    @Test
    fun rejectsMissingCategory() =
        runTest {
            assertRejected(budget)
        }

    @Test
    fun rejectsIncomeCategory() =
        runTest {
            database.categoryDao().upsertCategory(
                category.copy(type = "INCOME"),
            )

            assertRejected(budget)
        }

    @Test
    fun rejectsArchivedCategory() =
        runTest {
            database.categoryDao().upsertCategory(
                category.copy(isArchived = true),
            )

            assertRejected(budget)
        }

    @Test
    fun rejectsNonPositiveAmounts() =
        runTest {
            seedCategory()

            assertRejected(
                budget.copy(amount = Money(0L, "TRY")),
            )

            assertRejected(
                budget.copy(amount = Money(-100L, "TRY")),
            )
        }

    @Test
    fun rejectsBlankIdentifiers() =
        runTest {
            seedCategory()

            assertRejected(
                budget.copy(id = " "),
            )

            assertRejected(
                budget.copy(categoryId = " "),
            )
        }

    @Test
    fun archivedCategoryBudgetRemainsVisibleAndDeletable() =
        runTest {
            seedCategory()

            repository.saveBudget(budget)

            database.categoryDao().updateArchiveStatus(
                id = category.id,
                isArchived = true,
                updatedAt = 2000L,
            )

            assertEquals(
                budget,
                repository.observeBudget(budget.id).first(),
            )

            repository.deleteBudget(budget.id)

            assertNull(repository.getBudget(budget.id))
        }

    @Test
    fun observesSavedAndUpdatedBudget() =
        runTest {
            seedCategory()

            assertNull(
                repository.observeBudget(budget.id).first(),
            )

            repository.saveBudget(budget)

            assertEquals(
                budget,
                repository.observeBudget(budget.id).first(),
            )

            val updated =
                budget.copy(
                    amount = Money(30_000L, "TRY"),
                )

            repository.saveBudget(updated)

            assertEquals(
                updated,
                repository.observeBudget(budget.id).first(),
            )
        }

    private suspend fun seedCategory() {
        database.categoryDao().upsertCategory(category)
    }

    private suspend fun assertRejected(candidate: Budget) {
        val result =
            runCatching {
                repository.saveBudget(candidate)
            }

        assertTrue(
            result.exceptionOrNull() is IllegalArgumentException,
        )

        assertNull(repository.getBudget(candidate.id))
    }
}
