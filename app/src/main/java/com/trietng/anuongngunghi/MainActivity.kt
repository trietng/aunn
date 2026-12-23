package com.trietng.anuongngunghi

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.ui.main.MainViewModel
import com.trietng.anuongngunghi.ui.main.MonthlyExpenseScreen
import com.trietng.anuongngunghi.ui.theme.AnuongNgunghiTheme

class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels {
        val container = (application as AnuongNgunghiApp).container
        MainViewModel.Factory(
            repository = container.expenseRepository,
            settingsDataStore = container.settingsDataStore,
            backupManager = container.backupManager
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = when (uiState.themeMode) {
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
                AppThemeMode.LIGHT -> false
                AppThemeMode.DARK -> true
            }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    },
                    navigationBarStyle = if (darkTheme) {
                        SystemBarStyle.dark(Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                )
                onDispose {}
            }

            AnuongNgunghiTheme(darkTheme = darkTheme) {
                MonthlyExpenseScreen(
                    uiState = uiState,
                    onPreviousMonth = viewModel::goToPreviousMonth,
                    onNextMonth = viewModel::goToNextMonth,
                    onSelectMonth = viewModel::selectMonth,
                    onSuggestionQueryChange = viewModel::updateSuggestionQuery,
                    onSaveExpense = viewModel::saveExpense,
                    onDeleteExpense = viewModel::deleteExpense,
                    onRestoreExpense = viewModel::restoreExpense,
                    onDeleteSuggestion = viewModel::deleteSuggestion,
                    onUpdateTargetAmount = viewModel::setTargetAmount,
                    onUpdateThemeMode = viewModel::setThemeMode,
                    onExportBackupJson = viewModel::exportBackupJson,
                    onParseBackupJson = viewModel::parseBackupJson,
                    onRestoreBackup = viewModel::restoreBackup,
                    onExportMonthXlsx = viewModel::exportSelectedMonthXlsx
                )
            }
        }
    }
}
