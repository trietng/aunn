package com.trietng.anuongngunghi.data.repository

import androidx.room.withTransaction
import com.trietng.anuongngunghi.data.local.AppDatabase
import com.trietng.anuongngunghi.data.local.ExpenseDao
import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.local.SuggestionDao
import com.trietng.anuongngunghi.util.VietnameseTextNormalizer
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpensesForMonth(yearMonth: String): Flow<List<ExpenseEntity>>
    fun observeMonthlyTotal(yearMonth: String): Flow<Long>
    fun searchSuggestions(query: String, limit: Int = 8): Flow<List<ExpenseSuggestionEntity>>
    suspend fun addExpense(
        description: String,
        amountVnd: Long,
        yearMonth: String,
        dayOfMonth: Int
    ): Long
    suspend fun updateExpense(expense: ExpenseEntity)
    suspend fun deleteExpense(expense: ExpenseEntity)
    suspend fun restoreExpense(expense: ExpenseEntity): Long
    suspend fun deleteSuggestion(suggestion: ExpenseSuggestionEntity)
    suspend fun getAllExpenses(): List<ExpenseEntity>
    suspend fun getExpensesForMonth(yearMonth: String): List<ExpenseEntity>
    suspend fun getAllSuggestions(): List<ExpenseSuggestionEntity>
    suspend fun replaceAllData(
        expenses: List<ExpenseEntity>,
        suggestions: List<ExpenseSuggestionEntity>
    )
}

class RoomExpenseRepository(
    private val database: AppDatabase,
    private val expenseDao: ExpenseDao = database.expenseDao(),
    private val suggestionDao: SuggestionDao = database.suggestionDao()
) : ExpenseRepository {

    override fun observeExpensesForMonth(yearMonth: String): Flow<List<ExpenseEntity>> {
        return expenseDao.observeExpensesForMonth(yearMonth)
    }

    override fun observeMonthlyTotal(yearMonth: String): Flow<Long> {
        return expenseDao.observeMonthlyTotal(yearMonth)
    }

    override fun searchSuggestions(query: String, limit: Int): Flow<List<ExpenseSuggestionEntity>> {
        val normalized = VietnameseTextNormalizer.normalize(query)
        return if (normalized.isEmpty()) {
            suggestionDao.observeTopSuggestions(limit)
        } else {
            suggestionDao.searchSuggestions(normalized, limit)
        }
    }

    override suspend fun addExpense(
        description: String,
        amountVnd: Long,
        yearMonth: String,
        dayOfMonth: Int
    ): Long {
        val cleanDescription = description.trim()
        val now = System.currentTimeMillis()
        return database.withTransaction {
            val id = expenseDao.insert(
                ExpenseEntity(
                    description = cleanDescription,
                    amountVnd = amountVnd,
                    yearMonth = yearMonth,
                    dayOfMonth = dayOfMonth,
                    createdAt = now
                )
            )
            rememberSuggestion(cleanDescription, amountVnd, now)
            id
        }
    }

    override suspend fun updateExpense(expense: ExpenseEntity) {
        val cleanDescription = expense.description.trim()
        val now = System.currentTimeMillis()
        database.withTransaction {
            expenseDao.update(expense.copy(description = cleanDescription))
            rememberSuggestion(cleanDescription, expense.amountVnd, now)
        }
    }

    override suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.delete(expense)
    }

    override suspend fun restoreExpense(expense: ExpenseEntity): Long {
        return expenseDao.insert(expense)
    }

    override suspend fun deleteSuggestion(suggestion: ExpenseSuggestionEntity) {
        suggestionDao.delete(suggestion)
    }

    override suspend fun getAllExpenses(): List<ExpenseEntity> {
        return expenseDao.getAll()
    }

    override suspend fun getExpensesForMonth(yearMonth: String): List<ExpenseEntity> {
        return expenseDao.getExpensesForMonth(yearMonth)
    }

    override suspend fun getAllSuggestions(): List<ExpenseSuggestionEntity> {
        return suggestionDao.getAll()
    }

    override suspend fun replaceAllData(
        expenses: List<ExpenseEntity>,
        suggestions: List<ExpenseSuggestionEntity>
    ) {
        database.withTransaction {
            expenseDao.deleteAll()
            suggestionDao.deleteAll()
            if (expenses.isNotEmpty()) {
                expenseDao.insertAll(expenses)
            }
            if (suggestions.isNotEmpty()) {
                suggestionDao.insertAll(suggestions)
            }
        }
    }

    private suspend fun rememberSuggestion(description: String, amountVnd: Long, now: Long) {
        val normalized = VietnameseTextNormalizer.normalize(description)
        if (normalized.isEmpty()) return
        val existing = suggestionDao.findByNormalizedName(normalized)
        if (existing != null) {
            suggestionDao.incrementUsage(
                id = existing.id,
                name = description,
                lastAmountVnd = amountVnd,
                lastUsedAt = now
            )
        } else {
            suggestionDao.insert(
                ExpenseSuggestionEntity(
                    name = description,
                    normalizedName = normalized,
                    usageCount = 1,
                    lastAmountVnd = amountVnd,
                    lastUsedAt = now
                )
            )
        }
    }
}
