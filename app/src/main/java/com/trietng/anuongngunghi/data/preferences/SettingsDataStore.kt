package com.trietng.anuongngunghi.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        fun fromKey(key: String?): AppThemeMode {
            return entries.firstOrNull { it.name.equals(key, ignoreCase = true) } ?: SYSTEM
        }
    }
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "anuong_ngunghi_settings"
)

class SettingsDataStore(private val context: Context) {
    val targetAmount: Flow<Long> = context.settingsDataStore.data.map { prefs ->
        prefs[KEY_TARGET_AMOUNT] ?: DEFAULT_TARGET_AMOUNT
    }

    val themeMode: Flow<AppThemeMode> = context.settingsDataStore.data.map { prefs ->
        AppThemeMode.fromKey(prefs[KEY_THEME_MODE])
    }

    suspend fun setTargetAmount(amountVnd: Long) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_TARGET_AMOUNT] = amountVnd.coerceAtLeast(0L)
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    companion object {
        const val DEFAULT_TARGET_AMOUNT: Long = 4_000_000L
        private val KEY_TARGET_AMOUNT = longPreferencesKey("target_amount")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
