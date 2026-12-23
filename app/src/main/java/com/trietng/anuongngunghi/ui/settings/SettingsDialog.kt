package com.trietng.anuongngunghi.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.trietng.anuongngunghi.BuildConfig
import com.trietng.anuongngunghi.R
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore
import com.trietng.anuongngunghi.ui.addexpense.ShorthandAmountInput
import com.trietng.anuongngunghi.util.VndFormatter

private enum class AppLanguageOption(val tag: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    VIETNAMESE("vi")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    currentTargetAmount: Long,
    currentThemeMode: AppThemeMode,
    onSaveTargetAmount: (Long) -> Unit,
    onSaveThemeMode: (AppThemeMode) -> Unit,
    onBackupJsonClick: () -> Unit,
    onRestoreJsonClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val locale = LocalLocale.current.platformLocale
    var targetThousandsText by remember(currentTargetAmount) {
        mutableStateOf(VndFormatter.vndToThousandsText(currentTargetAmount))
    }
    val parsedTargetVnd = VndFormatter.parseThousandsToVnd(targetThousandsText)

    var selectedTheme by remember(currentThemeMode) { mutableStateOf(currentThemeMode) }

    val initialLanguage = remember {
        val currentTags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        when {
            currentTags.startsWith("vi", ignoreCase = true) -> AppLanguageOption.VIETNAMESE
            currentTags.startsWith("en", ignoreCase = true) -> AppLanguageOption.ENGLISH
            else -> AppLanguageOption.SYSTEM
        }
    }
    var selectedLanguage by remember { mutableStateOf(initialLanguage) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ShorthandAmountInput(
                    thousandsText = targetThousandsText,
                    onThousandsTextChange = { targetThousandsText = it },
                    label = stringResource(R.string.monthly_target_label),
                    supportingText = "${VndFormatter.formatVnd(parsedTargetVnd, locale)} • ${stringResource(R.string.monthly_target_helper)}"
                )

                TextButton(
                    onClick = {
                        targetThousandsText = VndFormatter.vndToThousandsText(
                            SettingsDataStore.DEFAULT_TARGET_AMOUNT
                        )
                    }
                ) {
                    Text(stringResource(R.string.reset_default_target))
                }

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.theme_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val themeOptions = listOf(
                    AppThemeMode.SYSTEM to R.string.theme_system,
                    AppThemeMode.LIGHT to R.string.theme_light,
                    AppThemeMode.DARK to R.string.theme_dark
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    themeOptions.forEachIndexed { index, (mode, labelRes) ->
                        SegmentedButton(
                            selected = selectedTheme == mode,
                            onClick = { selectedTheme = mode },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = themeOptions.size
                            )
                        ) {
                            Text(
                                text = stringResource(labelRes),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.language_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectableGroup()
                ) {
                    LanguageRadioRow(
                        label = stringResource(R.string.language_system),
                        selected = selectedLanguage == AppLanguageOption.SYSTEM,
                        onSelect = { selectedLanguage = AppLanguageOption.SYSTEM }
                    )
                    LanguageRadioRow(
                        label = stringResource(R.string.language_english),
                        selected = selectedLanguage == AppLanguageOption.ENGLISH,
                        onSelect = { selectedLanguage = AppLanguageOption.ENGLISH }
                    )
                    LanguageRadioRow(
                        label = stringResource(R.string.language_vietnamese),
                        selected = selectedLanguage == AppLanguageOption.VIETNAMESE,
                        onSelect = { selectedLanguage = AppLanguageOption.VIETNAMESE }
                    )
                }

                HorizontalDivider()

                Text(
                    text = stringResource(R.string.data_section_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackupJsonClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.backup_json),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onRestoreJsonClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.restore_json),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.app_version_footer, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveTargetAmount(parsedTargetVnd)
                    onSaveThemeMode(selectedTheme)
                    applyLanguage(selectedLanguage)
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.save))
            }
        }
    )
}

@Composable
private fun LanguageRadioRow(
    label: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                onClick = onSelect,
                role = Role.RadioButton
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

private fun applyLanguage(option: AppLanguageOption) {
    val locales = if (option.tag == null) {
        LocaleListCompat.getEmptyLocaleList()
    } else {
        LocaleListCompat.forLanguageTags(option.tag)
    }
    AppCompatDelegate.setApplicationLocales(locales)
}
