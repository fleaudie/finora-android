package com.fleaudie.finora.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.fleaudie.finora.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query(
        """
        SELECT * FROM categories
        ORDER BY is_archived ASC,
                 is_default DESC,
                 name COLLATE NOCASE ASC,
                 id ASC
        """,
    )
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT * FROM categories
        WHERE type = :type AND is_archived = 0
        ORDER BY is_default DESC,
                 name COLLATE NOCASE ASC,
                 id ASC
        """,
    )
    fun observeCategoriesByType(type: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    fun observeCategory(id: String): Flow<CategoryEntity?>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategory(id: String): CategoryEntity?

    @Upsert
    suspend fun upsertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaultCategories(categories: List<CategoryEntity>)

    @Query(
        """
        UPDATE categories
        SET is_archived = :isArchived,
            updated_at = :updatedAt
        WHERE id = :id
        """,
    )
    suspend fun updateArchiveStatus(
        id: String,
        isArchived: Boolean,
        updatedAt: Long,
    )
}
