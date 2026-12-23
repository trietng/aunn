package com.trietng.anuongngunghi.ui.addexpense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.trietng.anuongngunghi.R
import com.trietng.anuongngunghi.util.VndFormatter

@Composable
fun VndNotesPad(
    canUndo: Boolean,
    canClear: Boolean,
    onAddNote: (Long) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = LocalLocale.current.platformLocale
    val rows = VndFormatter.VND_NOTES.chunked(3)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        rows.forEach { rowNotes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowNotes.forEach { noteVnd ->
                    val accent = noteAccentColor(noteVnd)
                    val addNoteCd = stringResource(
                        R.string.add_note_cd,
                        VndFormatter.formatVnd(noteVnd, locale)
                    )
                    FilledTonalButton(
                        onClick = { onAddNote(noteVnd) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 54.dp)
                            .semantics { contentDescription = addNoteCd },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = accent.copy(alpha = 0.14f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = VndFormatter.formatNoteLabel(noteVnd, locale),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onUndo,
                enabled = canUndo,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Undo,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.undo_note))
            }
            OutlinedButton(
                onClick = onClear,
                enabled = canClear,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Clear,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.clear_amount))
            }
        }
    }
}

private fun noteAccentColor(noteVnd: Long): Color = when (noteVnd) {
    1_000L -> Color(0xFF8D7B4A)
    2_000L -> Color(0xFF6B7B8C)
    5_000L -> Color(0xFF4A6FA5)
    10_000L -> Color(0xFFC48B28)
    20_000L -> Color(0xFF2E7BB8)
    50_000L -> Color(0xFFC25978)
    100_000L -> Color(0xFF3A8D5C)
    200_000L -> Color(0xFFC95A42)
    500_000L -> Color(0xFF2B8EA6)
    else -> Color(0xFF607D8B)
}
