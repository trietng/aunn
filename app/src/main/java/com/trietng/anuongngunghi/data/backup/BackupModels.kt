package com.trietng.anuongngunghi.data.backup

import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore

data class BackupSettings(
    val targetAmountVnd: Long = SettingsDataStore.DEFAULT_TARGET_AMOUNT,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM
)

data class BackupSnapshot(
    val schemaVersion: Int = BackupJsonCodec.CURRENT_SCHEMA_VERSION,
    val appVersion: String? = null,
    val exportedAt: Long = System.currentTimeMillis(),
    val settings: BackupSettings = BackupSettings(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val suggestions: List<ExpenseSuggestionEntity> = emptyList()
)
