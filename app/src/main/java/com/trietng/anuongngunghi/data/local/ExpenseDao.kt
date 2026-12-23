package com.trietng.anuongngunghi.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query(
        """
        SELECT * FROM expenses
        WHERE yearMonth = :yearMonth
        ORDER BY dayOfMonth DESC, createdAt DESC
        """
    )
    fun observeExpensesForMonth(yearMonth: String): Flow<List<ExpenseEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(amountVnd), 0) FROM expenses
        WHERE yearMonth = :yearMonth
        """
    )
    fun observeMonthlyTotal(yearMonth: String): Flow<Long>

    @Query(
        """
        SELECT * FROM expenses
        ORDER BY yearMonth ASC, dayOfMonth ASC, createdAt ASC
        """
    )
    suspend fun getAll(): List<ExpenseEntity>

    @Query(
        """
        SELECT * FROM expenses
        WHERE yearMonth = :yearMonth
        ORDER BY dayOfMonth ASC, createdAt ASC
        """
    )
    suspend fun getExpensesForMonth(yearMonth: String): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(expenses: List<ExpenseEntity>)

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}
