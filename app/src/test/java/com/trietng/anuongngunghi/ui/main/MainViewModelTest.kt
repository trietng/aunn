package com.trietng.anuongngunghi.ui.main

import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore
import com.trietng.anuongngunghi.data.repository.ExpenseRepository
import com.trietng.anuongngunghi.util.VietnameseTextNormalizer
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun addExpense_updatesMonthlyTotalToPayAndRememberedSuggestionsWithLastAmount() = runTest {
        val repo = FakeExpenseRepository()
        val targetFlow = MutableStateFlow(SettingsDataStore.DEFAULT_TARGET_AMOUNT)
        val themeFlow = MutableStateFlow(AppThemeMode.SYSTEM)
        val vm = MainViewModel(
            repository = repo,
            targetAmountFlow = targetFlow,
            updateTargetAmount = { targetFlow.value = it },
            themeModeFlow = themeFlow,
            updateThemeMode = { themeFlow.value = it },
            todayProvider = { LocalDate.of(2026, 12, 10) }
        )

        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.uiState.collect {}
        }

        vm.saveExpense(
            existingExpense = null,
            description = "cơm sườn",
            amountVnd = 45_000L,
            dayOfMonth = 10
        )
        advanceUntilIdle()

        assertEquals(45_000L, vm.uiState.value.monthlyTotalVnd)
        assertEquals(3_955_000L, vm.uiState.value.toPayVnd)

        vm.updateSuggestionQuery("cơm")
        advanceUntilIdle()
        val suggestion = vm.uiState.value.suggestions.firstOrNull { it.name == "cơm sườn" }
        assertTrue(suggestion != null)
        assertEquals(45_000L, suggestion!!.lastAmountVnd)

        vm.deleteSuggestion(suggestion)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.suggestions.none { it.id == suggestion.id })

        vm.setTargetAmount(5_000_000L)
        advanceUntilIdle()
        assertEquals(4_955_000L, vm.uiState.value.toPayVnd)

        vm.selectMonth(YearMonth.of(2025, 3))
        advanceUntilIdle()
        assertEquals(YearMonth.of(2025, 3), vm.uiState.value.selectedMonth)

        vm.setThemeMode(AppThemeMode.DARK)
        advanceUntilIdle()
        assertEquals(AppThemeMode.DARK, vm.uiState.value.themeMode)

        collectJob.cancel()
    }

    private class FakeExpenseRepository : ExpenseRepository {
        private var nextId = 1L
        private val expenses = MutableStateFlow<List<ExpenseEntity>>(emptyList())
        private val suggestions = MutableStateFlow<List<ExpenseSuggestionEntity>>(emptyList())

        override fun observeExpensesForMonth(yearMonth: String): Flow<List<ExpenseEntity>> {
            return expenses.map { list -> list.filter { it.yearMonth == yearMonth } }
        }

        override fun observeMonthlyTotal(yearMonth: String): Flow<Long> {
            return observeExpensesForMonth(yearMonth).map { list -> list.sumOf { it.amountVnd } }
        }

        override fun searchSuggestions(query: String, limit: Int): Flow<List<ExpenseSuggestionEntity>> {
            val normalized = VietnameseTextNormalizer.normalize(query)
            return suggestions.map { list ->
                if (normalized.isEmpty()) list.take(limit)
                else list.filter { it.normalizedName.contains(normalized) }.take(limit)
            }
        }

        override suspend fun addExpense(
            description: String,
            amountVnd: Long,
            yearMonth: String,
            dayOfMonth: Int
        ): Long {
            val id = nextId++
            expenses.value = expenses.value + ExpenseEntity(
                id = id,
                description = description,
                amountVnd = amountVnd,
                yearMonth = yearMonth,
                dayOfMonth = dayOfMonth
            )
            val normalized = VietnameseTextNormalizer.normalize(description)
            val existing = suggestions.value.firstOrNull { it.normalizedName == normalized }
            suggestions.value = if (existing != null) {
                suggestions.value.map {
                    if (it.id == existing.id) {
                        it.copy(
                            name = description,
                            usageCount = it.usageCount + 1,
                            lastAmountVnd = amountVnd
                        )
                    } else {
                        it
                    }
                }
            } else {
                suggestions.value + ExpenseSuggestionEntity(
                    id = id,
                    name = description,
                    normalizedName = normalized,
                    lastAmountVnd = amountVnd
                )
            }
            return id
        }

        override suspend fun updateExpense(expense: ExpenseEntity) {
            expenses.value = expenses.value.map { if (it.id == expense.id) expense else it }
        }

        override suspend fun deleteExpense(expense: ExpenseEntity) {
            expenses.value = expenses.value.filterNot { it.id == expense.id }
        }

        override suspend fun restoreExpense(expense: ExpenseEntity): Long {
            expenses.value = expenses.value + expense
            return expense.id
        }

        override suspend fun deleteSuggestion(suggestion: ExpenseSuggestionEntity) {
            suggestions.value = suggestions.value.filterNot { it.id == suggestion.id }
        }

        override suspend fun getAllExpenses(): List<ExpenseEntity> = expenses.value

        override suspend fun getExpensesForMonth(yearMonth: String): List<ExpenseEntity> {
            return expenses.value.filter { it.yearMonth == yearMonth }
        }

        override suspend fun getAllSuggestions(): List<ExpenseSuggestionEntity> = suggestions.value

        override suspend fun replaceAllData(
            expenses: List<ExpenseEntity>,
            suggestions: List<ExpenseSuggestionEntity>
        ) {
            this.expenses.value = expenses
            this.suggestions.value = suggestions
        }
    }
}
