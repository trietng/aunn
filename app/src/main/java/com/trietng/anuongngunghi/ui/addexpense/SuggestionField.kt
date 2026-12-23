package com.trietng.anuongngunghi.ui.addexpense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.trietng.anuongngunghi.R
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.util.VndFormatter

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SuggestionField(
    value: String,
    suggestions: List<ExpenseSuggestionEntity>,
    onValueChange: (String) -> Unit,
    onSuggestionSelected: (ExpenseSuggestionEntity) -> Unit,
    onSuggestionDeleted: (ExpenseSuggestionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = LocalLocale.current.platformLocale
    val haptic = LocalHapticFeedback.current
    var pendingDelete by remember { mutableStateOf<ExpenseSuggestionEntity?>(null) }

    val visibleSuggestions = suggestions.filter {
        !it.name.equals(value.trim(), ignoreCase = true)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.what_is_it_for_label)) },
            placeholder = { Text(stringResource(R.string.what_is_it_for_placeholder)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next
            )
        )

        if (visibleSuggestions.isNotEmpty()) {
            Text(
                text = stringResource(R.string.suggestions_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = visibleSuggestions,
                    key = { it.id }
                ) { suggestion ->
                    val chipShape = RoundedCornerShape(8.dp)
                    val selectActionLabel = stringResource(R.string.suggestion_select_action)
                    val deleteActionLabel = stringResource(R.string.suggestion_delete_action)
                    val chipContentDescription = if (suggestion.lastAmountVnd > 0L) {
                        stringResource(
                            R.string.suggestion_with_amount_cd,
                            suggestion.name,
                            VndFormatter.formatVnd(suggestion.lastAmountVnd, locale)
                        )
                    } else {
                        suggestion.name
                    }
                    Surface(
                        shape = chipShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(chipShape)
                            .semantics(mergeDescendants = true) {
                                contentDescription = chipContentDescription
                            }
                            .combinedClickable(
                                role = Role.Button,
                                onClickLabel = selectActionLabel,
                                onLongClickLabel = deleteActionLabel,
                                onClick = { onSuggestionSelected(suggestion) },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    pendingDelete = suggestion
                                }
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = suggestion.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (suggestion.lastAmountVnd > 0L) {
                                Text(
                                    text = VndFormatter.formatCompactVnd(
                                        suggestion.lastAmountVnd,
                                        locale
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { suggestion ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.delete_suggestion_title)) },
            text = {
                Text(stringResource(R.string.delete_suggestion_message, suggestion.name))
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSuggestionDeleted(suggestion)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.delete))
                }
            }
        )
    }
}
