package com.trietng.anuongngunghi.ui.main

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trietng.anuongngunghi.R
import com.trietng.anuongngunghi.data.backup.BackupSnapshot
import com.trietng.anuongngunghi.data.export.XlsxLabels
import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.ui.addexpense.AddExpenseSheet
import com.trietng.anuongngunghi.ui.settings.SettingsDialog
import com.trietng.anuongngunghi.util.DateFormatter
import com.trietng.anuongngunghi.util.VndFormatter
import java.io.InputStream
import java.io.OutputStream
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

private val BACKUP_TIMESTAMP_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss")

private const val XLSX_MIME_TYPE =
    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyExpenseScreen(
    uiState: MainUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonth: (YearMonth) -> Unit,
    onSuggestionQueryChange: (String) -> Unit,
    onSaveExpense: (ExpenseEntity?, String, Long, Int) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onRestoreExpense: (ExpenseEntity) -> Unit,
    onDeleteSuggestion: (ExpenseSuggestionEntity) -> Unit,
    onUpdateTargetAmount: (Long) -> Unit,
    onUpdateThemeMode: (AppThemeMode) -> Unit,
    onExportBackupJson: suspend (OutputStream) -> BackupSnapshot,
    onParseBackupJson: suspend (InputStream) -> BackupSnapshot,
    onRestoreBackup: suspend (BackupSnapshot) -> Unit,
    onExportMonthXlsx: suspend (OutputStream, XlsxLabels) -> Int
) {
    val context = LocalContext.current
    val locale = LocalLocale.current.platformLocale
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showAddSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var pendingRestoreSnapshot by remember { mutableStateOf<BackupSnapshot?>(null) }

    fun showMessage(message: String) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val backupJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            runCatching {
                val stream = context.contentResolver.openOutputStream(uri)
                    ?: error("Unable to open output stream")
                stream.use { out -> onExportBackupJson(out) }
            }.onSuccess { snapshot ->
                showMessage(
                    context.getString(R.string.backup_success_message, snapshot.expenses.size)
                )
            }.onFailure {
                showMessage(context.getString(R.string.backup_error_message))
            }
        }
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            runCatching {
                val stream = context.contentResolver.openInputStream(uri)
                    ?: error("Unable to open input stream")
                stream.use { input -> onParseBackupJson(input) }
            }.onSuccess { snapshot ->
                pendingRestoreSnapshot = snapshot
            }.onFailure {
                showMessage(context.getString(R.string.restore_invalid_message))
            }
        }
    }

    val exportXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(XLSX_MIME_TYPE)
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        coroutineScope.launch {
            val labels = XlsxLabels(
                dateHeader = context.getString(R.string.xlsx_col_date),
                dayHeader = context.getString(R.string.xlsx_col_day),
                descriptionHeader = context.getString(R.string.xlsx_col_description),
                amountHeader = context.getString(R.string.xlsx_col_amount),
                totalLabel = context.getString(R.string.xlsx_row_total),
                targetLabel = context.getString(R.string.xlsx_row_target),
                toPayLabel = context.getString(R.string.xlsx_row_to_pay)
            )
            runCatching {
                val stream = context.contentResolver.openOutputStream(uri)
                    ?: error("Unable to open output stream")
                stream.use { out -> onExportMonthXlsx(out, labels) }
            }.onSuccess { count ->
                showMessage(
                    context.getString(
                        R.string.export_xlsx_success_message,
                        count,
                        DateFormatter.formatYearMonth(uiState.selectedMonth, locale)
                    )
                )
            }.onFailure {
                showMessage(context.getString(R.string.export_xlsx_error_message))
            }
        }
    }

    fun handleDeleteWithUndo(expense: ExpenseEntity) {
        onDeleteExpense(expense)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = context.getString(R.string.expense_deleted_message, expense.description),
                actionLabel = context.getString(R.string.undo),
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreExpense(expense)
            }
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            exportXlsxLauncher.launch("aunn-expenses-${uiState.selectedMonth}.xlsx")
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TableChart,
                            contentDescription = stringResource(
                                R.string.export_xlsx_month,
                                uiState.selectedMonth.toString()
                            )
                        )
                    }
                },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPreviousMonth) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                contentDescription = stringResource(R.string.previous_month_cd)
                            )
                        }
                        val pickMonthLabel = stringResource(R.string.pick_month_title)
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(
                                    role = Role.Button,
                                    onClickLabel = pickMonthLabel
                                ) { showMonthPicker = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DateFormatter.formatYearMonth(uiState.selectedMonth, locale),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Outlined.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onNextMonth) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.next_month_cd)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.settings_cd)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingExpense = null
                    showAddSheet = true
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = stringResource(R.string.add_expense_cd)
                )
            }
        },
        bottomBar = {
            BottomSummaryBar(
                monthlyTotalVnd = uiState.monthlyTotalVnd,
                targetAmountVnd = uiState.targetAmountVnd,
                toPayVnd = uiState.toPayVnd
            )
        }
    ) { innerPadding ->
        if (uiState.groupedExpenses.isEmpty()) {
            EmptyExpensesState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uiState.groupedExpenses.forEach { group ->
                    item(key = "day_header_${group.dayOfMonth}") {
                        DayGroupHeader(
                            group = group,
                            locale = locale,
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }
                    items(
                        items = group.expenses,
                        key = { it.id }
                    ) { expense ->
                        ExpenseItemCard(
                            expense = expense,
                            locale = locale,
                            onClick = {
                                editingExpense = expense
                                showAddSheet = true
                            },
                            onDelete = { handleDeleteWithUndo(expense) }
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddExpenseSheet(
            selectedMonth = uiState.selectedMonth,
            today = uiState.today,
            defaultDay = uiState.defaultDayForSelectedMonth,
            editingExpense = editingExpense,
            suggestions = uiState.suggestions,
            onQueryChange = onSuggestionQueryChange,
            onDeleteSuggestion = onDeleteSuggestion,
            onDismiss = {
                showAddSheet = false
                editingExpense = null
                onSuggestionQueryChange("")
            },
            onSave = { description, amountVnd, dayOfMonth ->
                onSaveExpense(editingExpense, description, amountVnd, dayOfMonth)
                showAddSheet = false
                editingExpense = null
                onSuggestionQueryChange("")
            },
            onDelete = { expense ->
                showAddSheet = false
                editingExpense = null
                onSuggestionQueryChange("")
                handleDeleteWithUndo(expense)
            }
        )
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            selectedMonth = uiState.selectedMonth,
            today = uiState.today,
            onMonthSelected = { month ->
                onSelectMonth(month)
                showMonthPicker = false
            },
            onDismiss = { showMonthPicker = false }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentTargetAmount = uiState.targetAmountVnd,
            currentThemeMode = uiState.themeMode,
            onSaveTargetAmount = onUpdateTargetAmount,
            onSaveThemeMode = onUpdateThemeMode,
            onBackupJsonClick = {
                showSettingsDialog = false
                val timestamp = LocalDateTime.now().format(BACKUP_TIMESTAMP_FORMATTER)
                backupJsonLauncher.launch("aunn-backup-$timestamp.json")
            },
            onRestoreJsonClick = {
                showSettingsDialog = false
                restoreJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    pendingRestoreSnapshot?.let { snapshot ->
        AlertDialog(
            onDismissRequest = { pendingRestoreSnapshot = null },
            title = { Text(stringResource(R.string.restore_confirm_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.restore_confirm_message,
                        snapshot.expenses.size,
                        snapshot.suggestions.size
                    )
                )
            },
            dismissButton = {
                TextButton(onClick = { pendingRestoreSnapshot = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingRestoreSnapshot = null
                        coroutineScope.launch {
                            runCatching {
                                onRestoreBackup(snapshot)
                            }.onSuccess {
                                showMessage(
                                    context.getString(
                                        R.string.restore_success_message,
                                        snapshot.expenses.size
                                    )
                                )
                            }.onFailure {
                                showMessage(context.getString(R.string.restore_error_message))
                            }
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.restore_confirm_action))
                }
            }
        )
    }
}

@Composable
private fun DayGroupHeader(
    group: DayExpenseGroup,
    locale: Locale,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { heading() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val dayTitle = if (group.isToday) {
            "${stringResource(R.string.today_label)} • ${stringResource(R.string.day_header_format, group.dayOfMonth)}"
        } else {
            stringResource(R.string.day_header_format, group.dayOfMonth)
        }
        Text(
            text = dayTitle,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = if (group.isToday) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        Text(
            text = VndFormatter.formatVnd(group.dayTotalVnd, locale),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ExpenseItemCard(
    expense: ExpenseEntity,
    locale: Locale,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = expense.description,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = VndFormatter.formatVnd(expense.amountVnd, locale),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 12.dp)
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(
                        R.string.delete_expense_item_cd,
                        expense.description
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyExpensesState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.empty_expenses_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.empty_expenses_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
