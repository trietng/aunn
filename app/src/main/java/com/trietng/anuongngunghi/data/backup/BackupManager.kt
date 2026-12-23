package com.trietng.anuongngunghi.data.backup

import com.trietng.anuongngunghi.BuildConfig
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore
import com.trietng.anuongngunghi.data.repository.ExpenseRepository
import java.io.InputStream
import java.io.OutputStream
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class BackupManager(
    private val repository: ExpenseRepository,
    private val settingsDataStore: SettingsDataStore
) {
    suspend fun exportJson(outputStream: OutputStream): BackupSnapshot = withContext(Dispatchers.IO) {
        val snapshot = BackupSnapshot(
            schemaVersion = BackupJsonCodec.CURRENT_SCHEMA_VERSION,
            appVersion = BuildConfig.VERSION_NAME,
            exportedAt = System.currentTimeMillis(),
            settings = BackupSettings(
                targetAmountVnd = settingsDataStore.targetAmount.first(),
                themeMode = settingsDataStore.themeMode.first()
            ),
            expenses = repository.getAllExpenses(),
            suggestions = repository.getAllSuggestions()
        )
        val json = BackupJsonCodec.encode(snapshot)
        outputStream.bufferedWriter(StandardCharsets.UTF_8).use { writer ->
            writer.write(json)
        }
        snapshot
    }

    suspend fun parseBackup(inputStream: InputStream): BackupSnapshot = withContext(Dispatchers.IO) {
        val raw = inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
        BackupJsonCodec.decode(raw)
    }

    suspend fun restoreBackup(snapshot: BackupSnapshot) = withContext(Dispatchers.IO) {
        repository.replaceAllData(
            expenses = snapshot.expenses,
            suggestions = snapshot.suggestions
        )
        settingsDataStore.setTargetAmount(snapshot.settings.targetAmountVnd)
        settingsDataStore.setThemeMode(snapshot.settings.themeMode)
    }
}
