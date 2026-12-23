package com.trietng.anuongngunghi

import android.app.Application
import com.trietng.anuongngunghi.data.backup.BackupManager
import com.trietng.anuongngunghi.data.local.AppDatabase
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore
import com.trietng.anuongngunghi.data.repository.ExpenseRepository
import com.trietng.anuongngunghi.data.repository.RoomExpenseRepository

class AppContainer(application: Application) {
    val database: AppDatabase by lazy { AppDatabase.getInstance(application) }
    val expenseRepository: ExpenseRepository by lazy { RoomExpenseRepository(database) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(application) }
    val backupManager: BackupManager by lazy { BackupManager(expenseRepository, settingsDataStore) }
}

class AnuongNgunghiApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
