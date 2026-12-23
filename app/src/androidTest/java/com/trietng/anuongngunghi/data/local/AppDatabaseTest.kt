package com.trietng.anuongngunghi.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.trietng.anuongngunghi.data.repository.RoomExpenseRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: RoomExpenseRepository

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        repository = RoomExpenseRepository(database)
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun writeOnceRememberEveryTime_andMonthlyTotal() = runTest {
        repository.addExpense("cơm sườn", 45_000L, "2026-12", 10)
        repository.addExpense("cà phê", 25_000L, "2026-12", 10)
        repository.addExpense("bún bò", 50_000L, "2026-11", 28)

        val decTotal = repository.observeMonthlyTotal("2026-12").first()
        assertEquals(70_000L, decTotal)

        val suggestionsWithDiacritic = repository.searchSuggestions("cơm").first()
        assertEquals(listOf("cơm sườn"), suggestionsWithDiacritic.map { it.name })

        val suggestionsWithoutDiacritic = repository.searchSuggestions("com").first()
        assertEquals(listOf("cơm sườn"), suggestionsWithoutDiacritic.map { it.name })
    }
}
