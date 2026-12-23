package com.trietng.anuongngunghi.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [Index(value = ["yearMonth", "dayOfMonth"])]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val description: String,
    val amountVnd: Long,
    val yearMonth: String,
    val dayOfMonth: Int,
    val createdAt: Long = System.currentTimeMillis()
)
