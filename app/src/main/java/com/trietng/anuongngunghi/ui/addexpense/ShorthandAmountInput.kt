package com.trietng.anuongngunghi.ui.addexpense

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.trietng.anuongngunghi.R
import java.text.DecimalFormatSymbols

@Composable
fun ShorthandAmountInput(
    thousandsText: String,
    onThousandsTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = stringResource(R.string.manual_amount_label),
    supportingText: String = stringResource(R.string.manual_amount_hint)
) {
    val sep = DecimalFormatSymbols.getInstance(LocalLocale.current.platformLocale).groupingSeparator

    OutlinedTextField(
        value = thousandsText,
        onValueChange = { raw ->
            val digitsOnly = raw.filter { it.isDigit() }.take(9)
            onThousandsTextChange(digitsOnly)
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text("0") },
        suffix = {
            Text(
                text = "${sep}000 ₫",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        supportingText = { Text(supportingText) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}
