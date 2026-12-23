package com.trietng.anuongngunghi.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.trietng.anuongngunghi.BuildConfig
import com.trietng.anuongngunghi.data.backup.BackupManager
import com.trietng.anuongngunghi.data.backup.BackupSnapshot
import com.trietng.anuongngunghi.data.export.XlsxExporter
import com.trietng.anuongngunghi.data.export.XlsxLabels
import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore
import com.trietng.anuongngunghi.data.repository.ExpenseRepository
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: ExpenseRepository,
    private val targetAmountFlow: Flow<Long>,
    private val updateTargetAmount: suspend (Long) -> Unit,
    private val themeModeFlow: Flow<AppThemeMode> = MutableStateFlow(AppThemeMode.SYSTEM),
    private val updateThemeMode: suspend (AppThemeMode) -> Unit = {},
    private val backupManager: BackupManager? = null,
    private val todayProvider: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.from(todayProvider()))
    private val suggestionQuery = MutableStateFlow("")

    private val expensesForMonth = selectedMonth.flatMapLatest { month ->
        repository.observeExpensesForMonth(month.toString())
    }

    private val monthlyTotal = selectedMonth.flatMapLatest { month ->
        repository.observeMonthlyTotal(month.toString())
    }

    private val suggestions = suggestionQuery.flatMapLatest { query ->
        repository.searchSuggestions(query)
    }

    private val settingsFlow = combine(targetAmountFlow, themeModeFlow, ::Pair)

    val uiState: StateFlow<MainUiState> = combine(
        selectedMonth,
        expensesForMonth,
        monthlyTotal,
        settingsFlow,
        suggestions
    ) { month, expenses, total, (targetAmount, themeMode), suggestionList ->
        val today = todayProvider()
        val isCurrentMonth = YearMonth.from(today) == month
        val groups = expenses
            .groupBy { it.dayOfMonth }
            .entries
            .sortedByDescending { it.key }
            .map { (day, items) ->
                DayExpenseGroup(
                    dayOfMonth = day,
                    isToday = isCurrentMonth && day == today.dayOfMonth,
                    dayTotalVnd = items.sumOf { it.amountVnd },
                    expenses = items
                )
            }
        MainUiState(
            selectedMonth = month,
            today = today,
            groupedExpenses = groups,
            monthlyTotalVnd = total,
            targetAmountVnd = targetAmount,
            themeMode = themeMode,
            suggestions = suggestionList
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(
            selectedMonth = selectedMonth.value,
            today = todayProvider()
        )
    )

    fun goToPreviousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun goToNextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun selectMonth(yearMonth: YearMonth) {
        selectedMonth.value = yearMonth
    }

    fun updateSuggestionQuery(query: String) {
        suggestionQuery.value = query
    }

    fun saveExpense(
        existingExpense: ExpenseEntity?,
        description: String,
        amountVnd: Long,
        dayOfMonth: Int
    ) {
        if (description.isBlank() || amountVnd <= 0L) return
        val month = selectedMonth.value
        val validDay = dayOfMonth.coerceIn(1, month.lengthOfMonth())
        viewModelScope.launch {
            if (existingExpense == null) {
                repository.addExpense(
                    description = description,
                    amountVnd = amountVnd,
                    yearMonth = month.toString(),
                    dayOfMonth = validDay
                )
            } else {
                repository.updateExpense(
                    existingExpense.copy(
                        description = description,
                        amountVnd = amountVnd,
                        dayOfMonth = validDay
                    )
                )
            }
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun restoreExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.restoreExpense(expense)
        }
    }

    fun deleteSuggestion(suggestion: ExpenseSuggestionEntity) {
        viewModelScope.launch {
            repository.deleteSuggestion(suggestion)
        }
    }

    fun setTargetAmount(amountVnd: Long) {
        viewModelScope.launch {
            updateTargetAmount(amountVnd.coerceAtLeast(0L))
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            updateThemeMode(mode)
        }
    }

    suspend fun exportBackupJson(outputStream: OutputStream): BackupSnapshot {
        val manager = requireNotNull(backupManager) { "BackupManager not configured" }
        return manager.exportJson(outputStream)
    }

    suspend fun parseBackupJson(inputStream: InputStream): BackupSnapshot {
        val manager = requireNotNull(backupManager) { "BackupManager not configured" }
        return manager.parseBackup(inputStream)
    }

    suspend fun restoreBackup(snapshot: BackupSnapshot) {
        val manager = requireNotNull(backupManager) { "BackupManager not configured" }
        manager.restoreBackup(snapshot)
    }

    suspend fun exportSelectedMonthXlsx(
        outputStream: OutputStream,
        labels: XlsxLabels
    ): Int = withContext(Dispatchers.IO) {
        val month = selectedMonth.value
        val expenses = repository.getExpensesForMonth(month.toString())
        val targetAmount = targetAmountFlow.first()
        XlsxExporter.exportMonth(
            yearMonth = month,
            expenses = expenses,
            targetAmountVnd = targetAmount,
            outputStream = outputStream,
            labels = labels,
            appVersion = BuildConfig.VERSION_NAME
        )
        expenses.size
    }

    class Factory(
        private val repository: ExpenseRepository,
        private val settingsDataStore: SettingsDataStore,
        private val backupManager: BackupManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                repository = repository,
                targetAmountFlow = settingsDataStore.targetAmount,
                updateTargetAmount = settingsDataStore::setTargetAmount,
                themeModeFlow = settingsDataStore.themeMode,
                updateThemeMode = settingsDataStore::setThemeMode,
                backupManager = backupManager
            ) as T
        }
    }
}
