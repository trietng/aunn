package com.trietng.anuongngunghi.ui.addexpense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.trietng.anuongngunghi.R
import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.util.DateFormatter
import com.trietng.anuongngunghi.util.VndFormatter
import java.time.LocalDate
import java.time.YearMonth

private enum class AmountInputMode {
    NOTES,
    MANUAL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseSheet(
    selectedMonth: YearMonth,
    today: LocalDate,
    defaultDay: Int,
    editingExpense: ExpenseEntity?,
    suggestions: List<ExpenseSuggestionEntity>,
    onQueryChange: (String) -> Unit,
    onDeleteSuggestion: (ExpenseSuggestionEntity) -> Unit,
    onDismiss: () -> Unit,
    onSave: (description: String, amountVnd: Long, dayOfMonth: Int) -> Unit,
    onDelete: ((ExpenseEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val locale = LocalLocale.current.platformLocale

    var description by remember(editingExpense) {
        mutableStateOf(editingExpense?.description.orEmpty())
    }
    var selectedDay by remember(editingExpense, defaultDay) {
        mutableIntStateOf(editingExpense?.dayOfMonth ?: defaultDay)
    }
    var amountVnd by remember(editingExpense) {
        mutableLongStateOf(editingExpense?.amountVnd ?: 0L)
    }
    var manualThousandsText by remember(editingExpense) {
        mutableStateOf(VndFormatter.vndToThousandsText(editingExpense?.amountVnd ?: 0L))
    }
    var inputMode by remember { mutableStateOf(AmountInputMode.NOTES) }
    val noteHistory = remember(editingExpense) { mutableStateListOf<Long>() }
    var wasAmountAutoFilled by remember(editingExpense) { mutableStateOf(false) }
    var showDayPicker by remember { mutableStateOf(false) }

    LaunchedEffect(description) {
        onQueryChange(description)
    }

    val isTodaySelected = YearMonth.from(today) == selectedMonth && selectedDay == today.dayOfMonth

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (editingExpense == null) R.string.add_expense_title
                        else R.string.edit_expense_title
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (editingExpense != null && onDelete != null) {
                    IconButton(onClick = { onDelete(editingExpense) }) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.delete_expense_cd),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            SuggestionField(
                value = description,
                suggestions = suggestions,
                onValueChange = { description = it },
                onSuggestionSelected = { suggestion ->
                    description = suggestion.name
                    if (suggestion.lastAmountVnd > 0L && (amountVnd == 0L || wasAmountAutoFilled)) {
                        amountVnd = suggestion.lastAmountVnd
                        manualThousandsText = VndFormatter.vndToThousandsText(suggestion.lastAmountVnd)
                        noteHistory.clear()
                        wasAmountAutoFilled = true
                    }
                },
                onSuggestionDeleted = onDeleteSuggestion
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.day_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = { showDayPicker = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarToday,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    val dayText = stringResource(R.string.day_header_format, selectedDay)
                    val display = if (isTodaySelected) {
                        "$dayText • ${stringResource(R.string.today_label)}"
                    } else {
                        "$dayText • ${DateFormatter.formatYearMonth(selectedMonth, locale)}"
                    }
                    Text(display)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.amount_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = VndFormatter.formatVnd(amountVnd, locale),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics {
                        liveRegion = LiveRegionMode.Polite
                    }
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = inputMode == AmountInputMode.NOTES,
                    onClick = { inputMode = AmountInputMode.NOTES },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Text(stringResource(R.string.mode_notes))
                }
                SegmentedButton(
                    selected = inputMode == AmountInputMode.MANUAL,
                    onClick = {
                        manualThousandsText = VndFormatter.vndToThousandsText(amountVnd)
                        inputMode = AmountInputMode.MANUAL
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Text(stringResource(R.string.mode_manual))
                }
            }

            when (inputMode) {
                AmountInputMode.NOTES -> {
                    VndNotesPad(
                        canUndo = noteHistory.isNotEmpty(),
                        canClear = amountVnd > 0L,
                        onAddNote = { note ->
                            amountVnd += note
                            noteHistory.add(note)
                            manualThousandsText = VndFormatter.vndToThousandsText(amountVnd)
                            wasAmountAutoFilled = false
                        },
                        onUndo = {
                            if (noteHistory.isNotEmpty()) {
                                val last = noteHistory.removeAt(noteHistory.lastIndex)
                                amountVnd = (amountVnd - last).coerceAtLeast(0L)
                                manualThousandsText = VndFormatter.vndToThousandsText(amountVnd)
                                wasAmountAutoFilled = false
                            }
                        },
                        onClear = {
                            amountVnd = 0L
                            noteHistory.clear()
                            manualThousandsText = ""
                            wasAmountAutoFilled = false
                        }
                    )
                }

                AmountInputMode.MANUAL -> {
                    ShorthandAmountInput(
                        thousandsText = manualThousandsText,
                        onThousandsTextChange = { digits ->
                            manualThousandsText = digits
                            amountVnd = VndFormatter.parseThousandsToVnd(digits)
                            noteHistory.clear()
                            wasAmountAutoFilled = false
                        }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = { onSave(description.trim(), amountVnd, selectedDay) },
                enabled = description.isNotBlank() && amountVnd > 0L,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.save),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }

    if (showDayPicker) {
        DayOfMonthPickerDialog(
            selectedMonth = selectedMonth,
            selectedDay = selectedDay,
            today = today,
            onDaySelected = { day ->
                selectedDay = day
                showDayPicker = false
            },
            onDismiss = { showDayPicker = false }
        )
    }
}

@Composable
private fun DayOfMonthPickerDialog(
    selectedMonth: YearMonth,
    selectedDay: Int,
    today: LocalDate,
    onDaySelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val days = (1..selectedMonth.lengthOfMonth()).toList()
    val isCurrentMonth = YearMonth.from(today) == selectedMonth

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.pick_day_title)) },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 48.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(days) { day ->
                    val isSelected = day == selectedDay
                    val isToday = isCurrentMonth && day == today.dayOfMonth
                    val dayCd = if (isToday) {
                        stringResource(R.string.day_today_cd, day)
                    } else {
                        stringResource(R.string.day_header_format, day)
                    }
                    val cellModifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics {
                            selected = isSelected
                            contentDescription = dayCd
                        }
                    if (isSelected) {
                        Button(
                            onClick = { onDaySelected(day) },
                            modifier = cellModifier,
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(day.toString())
                        }
                    } else if (isToday) {
                        FilledTonalButton(
                            onClick = { onDaySelected(day) },
                            modifier = cellModifier,
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(day.toString(), fontWeight = FontWeight.Bold)
                        }
                    } else {
                        TextButton(
                            onClick = { onDaySelected(day) },
                            modifier = cellModifier,
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(day.toString())
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
