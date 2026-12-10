package com.fleaudie.finora.feature.analytics

import com.fleaudie.finora.core.model.AnalyticsData
import com.fleaudie.finora.core.model.AnalyticsPeriod
import com.fleaudie.finora.core.model.Category
import com.fleaudie.finora.core.model.CategoryColor
import com.fleaudie.finora.core.model.CategoryIcon
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.core.model.Money
import com.fleaudie.finora.core.model.Transaction
import com.fleaudie.finora.core.model.TransactionType
import com.fleaudie.finora.domain.usecase.CalculateAnalyticsUseCase
import com.fleaudie.finora.domain.usecase.ObserveAnalyticsUseCase
import com.fleaudie.finora.testing.FakeCategoryRepository
import com.fleaudie.finora.testing.FakeTransactionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveAnalyticsUseCaseTest {
    private val transactionRepository = FakeTransactionRepository()
    private val categoryRepository = FakeCategoryRepository()

    private val useCase =
        ObserveAnalyticsUseCase(
            transactionRepository = transactionRepository,
            categoryRepository = categoryRepository,
            calculateAnalyticsUseCase = CalculateAnalyticsUseCase(),
        )

    private val period =
        AnalyticsPeriod.forMonth(
            yearMonth = YearMonth.of(2026, 12),
            zoneId = ZoneId.of("UTC"),
        )

    private val now =
        Instant.parse("2026-12-10T12:00:00Z").toEpochMilli()

    private val category =
        Category(
            id = "category-1",
            name = "Food",
            type = CategoryType.EXPENSE,
            icon = CategoryIcon.entries.first(),
            color = CategoryColor.entries.first(),
            createdAt = now,
            updatedAt = now,
        )

    private val transaction =
        Transaction(
            id = "transaction-1",
            type = TransactionType.EXPENSE,
            amount = Money(10_000L, "TRY"),
            accountId = "account-1",
            categoryId = category.id,
            occurredAt = now,
            createdAt = now,
            updatedAt = now,
        )

    @Test
    fun `returns empty analytics without transactions`() =
        runTest {
            val result = useCase(period).first()

            assertEquals(period, result.period)
            assertTrue(result.currencyAnalytics.isEmpty())
        }

    @Test
    fun `calculates analytics from repository data`() =
        runTest {
            categoryRepository.saveCategory(category)
            transactionRepository.saveTransaction(transaction)

            val result =
                useCase(period)
                    .first()
                    .currencyAnalytics
                    .single()

            assertEquals(
                Money(10_000L, "TRY"),
                result.summary.totalExpense,
            )

            assertEquals(
                category,
                result.expenseBreakdown.single().category,
            )
        }

    @Test
    fun `reacts to transaction creation update and deletion`() =
        runTest {
            val emissions = mutableListOf<AnalyticsData>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase(period).collect {
                    emissions.add(it)
                }
            }

            runCurrent()

            assertTrue(
                emissions.last().currencyAnalytics.isEmpty(),
            )

            transactionRepository.saveTransaction(transaction)
            runCurrent()

            assertEquals(
                Money(10_000L, "TRY"),
                emissions
                    .last()
                    .currencyAnalytics
                    .single()
                    .summary.totalExpense,
            )

            transactionRepository.saveTransaction(
                transaction.copy(
                    amount = Money(20_000L, "TRY"),
                    updatedAt = now + 1L,
                ),
            )

            runCurrent()

            assertEquals(
                Money(20_000L, "TRY"),
                emissions
                    .last()
                    .currencyAnalytics
                    .single()
                    .summary.totalExpense,
            )

            transactionRepository.deleteTransaction(transaction.id)
            runCurrent()

            assertTrue(
                emissions.last().currencyAnalytics.isEmpty(),
            )
        }

    @Test
    fun `reacts to category metadata updates`() =
        runTest {
            categoryRepository.saveCategory(category)
            transactionRepository.saveTransaction(transaction)

            val emissions = mutableListOf<AnalyticsData>()

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler),
            ) {
                useCase(period).collect {
                    emissions.add(it)
                }
            }

            runCurrent()

            val updatedCategory =
                category.copy(
                    name = "Groceries",
                    updatedAt = now + 1L,
                )

            categoryRepository.saveCategory(updatedCategory)
            runCurrent()

            assertEquals(
                updatedCategory,
                emissions
                    .last()
                    .currencyAnalytics
                    .single()
                    .expenseBreakdown
                    .single()
                    .category,
            )
        }

    @Test
    fun `preserves archived category in historical analytics`() =
        runTest {
            categoryRepository.saveCategory(category)
            transactionRepository.saveTransaction(transaction)

            categoryRepository.archiveCategory(
                id = category.id,
                updatedAt = now + 1L,
            )

            val result =
                useCase(period)
                    .first()
                    .currencyAnalytics
                    .single()
                    .expenseBreakdown
                    .single()

            assertEquals(
                Money(10_000L, "TRY"),
                result.totalAmount,
            )

            assertTrue(result.category?.isArchived == true)
        }

    @Test
    fun `preserves transactions without category metadata`() =
        runTest {
            transactionRepository.saveTransaction(transaction)

            val result =
                useCase(period)
                    .first()
                    .currencyAnalytics
                    .single()
                    .expenseBreakdown
                    .single()

            assertNull(result.category)

            assertEquals(
                Money(10_000L, "TRY"),
                result.totalAmount,
            )
        }
}
