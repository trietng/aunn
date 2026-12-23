package com.trietng.anuongngunghi.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SuggestionDao {
    @Query(
        """
        SELECT * FROM expense_suggestions
        WHERE normalizedName LIKE '%' || :queryNormalized || '%'
        ORDER BY
            CASE WHEN normalizedName LIKE :queryNormalized || '%' THEN 0 ELSE 1 END,
            usageCount DESC,
            lastUsedAt DESC
        LIMIT :limit
        """
    )
    fun searchSuggestions(
        queryNormalized: String,
        limit: Int = 8
    ): Flow<List<ExpenseSuggestionEntity>>

    @Query(
        """
        SELECT * FROM expense_suggestions
        ORDER BY usageCount DESC, lastUsedAt DESC
        LIMIT :limit
        """
    )
    fun observeTopSuggestions(limit: Int = 6): Flow<List<ExpenseSuggestionEntity>>

    @Query(
        """
        SELECT * FROM expense_suggestions
        ORDER BY usageCount DESC, lastUsedAt DESC
        """
    )
    suspend fun getAll(): List<ExpenseSuggestionEntity>

    @Query(
        """
        SELECT * FROM expense_suggestions
        WHERE normalizedName = :normalizedName
        LIMIT 1
        """
    )
    suspend fun findByNormalizedName(normalizedName: String): ExpenseSuggestionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(suggestion: ExpenseSuggestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(suggestions: List<ExpenseSuggestionEntity>)

    @Query(
        """
        UPDATE expense_suggestions
        SET name = :name,
            usageCount = usageCount + 1,
            lastAmountVnd = :lastAmountVnd,
            lastUsedAt = :lastUsedAt
        WHERE id = :id
        """
    )
    suspend fun incrementUsage(
        id: Long,
        name: String,
        lastAmountVnd: Long,
        lastUsedAt: Long
    )

    @Delete
    suspend fun delete(suggestion: ExpenseSuggestionEntity)

    @Query("DELETE FROM expense_suggestions")
    suspend fun deleteAll()
}
