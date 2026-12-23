package com.trietng.anuongngunghi.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expense_suggestions",
    indices = [Index(value = ["normalizedName"], unique = true)]
)
data class ExpenseSuggestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val normalizedName: String,
    val usageCount: Int = 1,
    val lastAmountVnd: Long = 0L,
    val lastUsedAt: Long = System.currentTimeMillis()
)
