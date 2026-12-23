package com.trietng.anuongngunghi.ui.main

import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore
import com.trietng.anuongngunghi.util.VndFormatter
import java.time.LocalDate
import java.time.YearMonth

data class DayExpenseGroup(
    val dayOfMonth: Int,
    val isToday: Boolean,
    val dayTotalVnd: Long,
    val expenses: List<ExpenseEntity>
)

data class MainUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val today: LocalDate = LocalDate.now(),
    val groupedExpenses: List<DayExpenseGroup> = emptyList(),
    val monthlyTotalVnd: Long = 0L,
    val targetAmountVnd: Long = SettingsDataStore.DEFAULT_TARGET_AMOUNT,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val suggestions: List<ExpenseSuggestionEntity> = emptyList()
) {
    val toPayVnd: Long
        get() = VndFormatter.calculateToPay(targetAmountVnd, monthlyTotalVnd)

    val defaultDayForSelectedMonth: Int
        get() = if (YearMonth.from(today) == selectedMonth) {
            today.dayOfMonth
        } else {
            selectedMonth.lengthOfMonth()
        }
}
