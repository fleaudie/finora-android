package com.fleaudie.finora.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.fleaudie.finora.data.local.entity.BudgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query(
        """
        SELECT * FROM budgets
        WHERE year_month = :yearMonth
        ORDER BY category_id ASC, currency_code ASC, id ASC
        """,
    )
    fun observeBudgetsByMonth(yearMonth: String): Flow<List<BudgetEntity>>

    @Query(
        """
        SELECT * FROM budgets
        WHERE id = :id
        """,
    )
    fun observeBudget(id: String): Flow<BudgetEntity?>

    @Query(
        """
        SELECT * FROM budgets
        WHERE id = :id
        """,
    )
    suspend fun getBudget(id: String): BudgetEntity?

    @Query(
        """
        SELECT EXISTS(
            SELECT 1 FROM budgets
            WHERE category_id = :categoryId
              AND year_month = :yearMonth
              AND currency_code = :currencyCode
              AND id != :excludedId
        )
        """,
    )
    suspend fun hasConflictingBudget(
        categoryId: String,
        yearMonth: String,
        currencyCode: String,
        excludedId: String,
    ): Boolean

    @Upsert
    suspend fun upsertBudget(budget: BudgetEntity)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudget(id: String)
}
