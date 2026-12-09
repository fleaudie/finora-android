package com.fleaudie.finora.data.repository

import androidx.room.withTransaction
import com.fleaudie.finora.core.model.Budget
import com.fleaudie.finora.core.model.CategoryType
import com.fleaudie.finora.data.local.FinoraDatabase
import com.fleaudie.finora.data.local.dao.BudgetDao
import com.fleaudie.finora.data.mapper.toDomain
import com.fleaudie.finora.data.mapper.toEntity
import com.fleaudie.finora.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.YearMonth
import javax.inject.Inject

internal class BudgetRepositoryImpl
    @Inject
    constructor(
        private val database: FinoraDatabase,
        private val budgetDao: BudgetDao,
    ) : BudgetRepository {
        override fun observeBudgetsByMonth(month: YearMonth): Flow<List<Budget>> =
            budgetDao
                .observeBudgetsByMonth(month.toString())
                .map { entities ->
                    entities.map { it.toDomain() }
                }

        override fun observeBudget(id: String): Flow<Budget?> =
            budgetDao.observeBudget(id).map { entity ->
                entity?.toDomain()
            }

        override suspend fun getBudget(id: String): Budget? = budgetDao.getBudget(id)?.toDomain()

        override suspend fun saveBudget(budget: Budget) {
            require(budget.id.isNotBlank()) {
                "Budget ID must not be blank."
            }

            require(budget.categoryId.isNotBlank()) {
                "Category ID must not be blank."
            }

            require(budget.amount.amountInMinorUnits > 0) {
                "Budget amount must be positive."
            }

            database.withTransaction {
                validateCategory(budget.categoryId)
                validateUniqueness(budget)

                budgetDao.upsertBudget(budget.toEntity())
            }
        }

        override suspend fun deleteBudget(id: String) {
            budgetDao.deleteBudget(id)
        }

        private suspend fun validateCategory(categoryId: String) {
            val category =
                requireNotNull(
                    database.categoryDao().getCategory(categoryId),
                ) {
                    "Category does not exist."
                }

            require(!category.isArchived) {
                "Category is archived."
            }

            require(category.type == CategoryType.EXPENSE.name) {
                "Budget category must be an expense category."
            }
        }

        private suspend fun validateUniqueness(budget: Budget) {
            val hasConflict =
                budgetDao.hasConflictingBudget(
                    categoryId = budget.categoryId,
                    yearMonth = budget.month.toString(),
                    currencyCode = budget.amount.currencyCode,
                    excludedId = budget.id,
                )

            require(!hasConflict) {
                "A budget already exists for this category, month and currency."
            }
        }
    }
