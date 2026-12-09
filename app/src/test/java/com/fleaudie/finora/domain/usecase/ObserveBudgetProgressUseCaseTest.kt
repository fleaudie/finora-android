package com.fleaudie.finora.domain.usecase

import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.BudgetProgress
import com.fleaudie.finora.core.model.BudgetStatus
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.testing.FakeBudgetRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveBudgetProgressUseCaseTest {
    private val budgetRepository = FakeBudgetRepository()
    private val transactionRepository = FakeTransactionRepository()

    private val useCase =
        ObserveBudgetProgressUseCase(
            budgetRepository = budgetRepository,
            transactionRepository = transactionRepository,
            calculateBudgetProgressUseCase =
                CalculateBudgetProgressUseCase(),
        )

    private val month = YearMonth.of(2026, 12)
    private val zoneId = ZoneId.of("UTC")

    private val timestamp =
        Instant.parse("2026-12-15T12:00:00Z").toEpochMilli()

    private val budget =
        Budget(
            id = "budget-1",
            categoryId = "food",
            month = month,
            amount = Money(10_000L, "TRY"),
        )

    private val expense =
        Transaction(
            id = "transaction-1",
            type = TransactionType.EXPENSE,
            amount = Money(5_000L, "TRY"),
            accountId = "account-1",
            categoryId = budget.categoryId,
            note = "",
            occurredAt = timestamp,
            createdAt = timestamp,
            updatedAt = timestamp,
        )

    @Test
    fun `returns empty list when no budgets exist`() =
        runTest {
            val result =
                useCase(
                    month = month,
                    zoneId = zoneId,
                ).first()

            assertTrue(result.isEmpty())
        }

    @Test
    fun `returns zero spending when no transactions exist`() =
        runTest {
            budgetRepository.saveBudget(budget)

            val result =
                useCase(month, zoneId)
                    .first()
                    .single()

            assertEquals(budget, result.budget)
            assertEquals(Money(0L, "TRY"), result.spentAmount)
            assertEquals(
                Money(10_000L, "TRY"),
                result.remainingAmount,
            )
            assertEquals(BudgetStatus.NORMAL, result.status)
        }

    @Test
    fun `returns budgets only for selected month`() =
        runTest {
            budgetRepository.setBudgets(
                listOf(
                    budget,
                    budget.copy(
                        id = "previous-budget",
                        month = month.minusMonths(1),
                    ),
                    budget.copy(
                        id = "next-budget",
                        month = month.plusMonths(1),
                    ),
                ),
            )

            val result = useCase(month, zoneId).first()

            assertEquals(1, result.size)
            assertEquals(budget, result.single().budget)
        }

    @Test
    fun `existing expenses are included when budget is created`() =
        runTest {
            transactionRepository.saveTransaction(expense)
            budgetRepository.saveBudget(budget)

            val result =
                useCase(month, zoneId)
                    .first()
                    .single()

            assertEquals(
                Money(5_000L, "TRY"),
                result.spentAmount,
            )
            assertEquals(
                Money(5_000L, "TRY"),
                result.remainingAmount,
            )
            assertEquals(BudgetStatus.NORMAL, result.status)
        }

    @Test
    fun `reacts to transaction creation update and deletion`() =
        runTest {
            budgetRepository.saveBudget(budget)

            val observed = mutableListOf<List<BudgetProgress>>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase(month, zoneId).collect {
                    observed.add(it)
                }
            }

            runCurrent()

            assertEquals(
                Money(0L, "TRY"),
                observed.last().single().spentAmount,
            )

            transactionRepository.saveTransaction(expense)

            runCurrent()

            assertEquals(
                Money(5_000L, "TRY"),
                observed.last().single().spentAmount,
            )

            transactionRepository.saveTransaction(
                expense.copy(amount = Money(12_000L, "TRY")),
            )

            runCurrent()

            assertEquals(
                BudgetStatus.EXCEEDED,
                observed.last().single().status,
            )

            transactionRepository.deleteTransaction(expense.id)

            runCurrent()

            assertEquals(
                Money(0L, "TRY"),
                observed.last().single().spentAmount,
            )
            assertEquals(
                BudgetStatus.NORMAL,
                observed.last().single().status,
            )
        }

    @Test
    fun `reacts to budget creation update and deletion`() =
        runTest {
            transactionRepository.saveTransaction(expense)

            val observed = mutableListOf<List<BudgetProgress>>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase(month, zoneId).collect {
                    observed.add(it)
                }
            }

            runCurrent()

            assertTrue(observed.last().isEmpty())

            budgetRepository.saveBudget(budget)

            runCurrent()

            assertEquals(
                50.0,
                observed.last().single().usagePercentage,
                0.000001,
            )

            budgetRepository.saveBudget(
                budget.copy(amount = Money(5_000L, "TRY")),
            )

            runCurrent()

            assertEquals(
                BudgetStatus.LIMIT_REACHED,
                observed.last().single().status,
            )

            budgetRepository.deleteBudget(budget.id)

            runCurrent()

            assertTrue(observed.last().isEmpty())
            assertEquals(
                expense,
                transactionRepository.getTransaction(expense.id),
            )
        }

    @Test
    fun `calculates each currency independently`() =
        runTest {
            val usdBudget =
                budget.copy(
                    id = "usd-budget",
                    amount = Money(20_000L, "USD"),
                )

            budgetRepository.setBudgets(
                listOf(budget, usdBudget),
            )

            transactionRepository.saveTransaction(expense)

            transactionRepository.saveTransaction(
                expense.copy(
                    id = "usd-expense",
                    amount = Money(16_000L, "USD"),
                    accountId = "usd-account",
                ),
            )

            val result =
                useCase(month, zoneId)
                    .first()
                    .associateBy { it.budget.id }

            val tryProgress = result.getValue(budget.id)
            val usdProgress = result.getValue(usdBudget.id)

            assertEquals(
                Money(5_000L, "TRY"),
                tryProgress.spentAmount,
            )
            assertEquals(
                Money(16_000L, "USD"),
                usdProgress.spentAmount,
            )
            assertEquals(BudgetStatus.NORMAL, tryProgress.status)
            assertEquals(BudgetStatus.WARNING, usdProgress.status)
        }

    @Test
    fun `calculates each category independently`() =
        runTest {
            val transportBudget =
                budget.copy(
                    id = "transport-budget",
                    categoryId = "transport",
                )

            budgetRepository.setBudgets(
                listOf(budget, transportBudget),
            )

            transactionRepository.saveTransaction(expense)

            transactionRepository.saveTransaction(
                expense.copy(
                    id = "transport-expense",
                    categoryId = transportBudget.categoryId,
                    amount = Money(8_000L, "TRY"),
                ),
            )

            val result =
                useCase(month, zoneId)
                    .first()
                    .associateBy { it.budget.id }

            assertEquals(
                Money(5_000L, "TRY"),
                result.getValue(budget.id).spentAmount,
            )
            assertEquals(
                Money(8_000L, "TRY"),
                result.getValue(transportBudget.id).spentAmount,
            )
        }

    @Test
    fun `irrelevant transactions do not emit duplicate progress`() =
        runTest {
            budgetRepository.saveBudget(budget)

            val observed = mutableListOf<List<BudgetProgress>>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase(month, zoneId).collect {
                    observed.add(it)
                }
            }

            runCurrent()

            assertEquals(1, observed.size)

            transactionRepository.saveTransaction(
                expense.copy(categoryId = "unrelated-category"),
            )

            runCurrent()

            assertEquals(1, observed.size)

            transactionRepository.saveTransaction(expense)

            runCurrent()

            assertEquals(2, observed.size)
            assertEquals(
                Money(5_000L, "TRY"),
                observed.last().single().spentAmount,
            )
        }
}
