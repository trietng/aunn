package com.trietng.anuongngunghi.data.backup

import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupJsonCodecTest {

    @Test
    fun encodeAndDecode_roundTripsVietnameseDataAndSettings() {
        val snapshot = BackupSnapshot(
            schemaVersion = 1,
            appVersion = "1.0.0",
            exportedAt = 1_766_460_000_000L,
            settings = BackupSettings(
                targetAmountVnd = 5_500_000L,
                themeMode = AppThemeMode.DARK
            ),
            expenses = listOf(
                ExpenseEntity(
                    id = 10L,
                    description = "Cơm sườn bì chả",
                    amountVnd = 45_000L,
                    yearMonth = "2026-12",
                    dayOfMonth = 23,
                    createdAt = 1_766_459_000_000L
                ),
                ExpenseEntity(
                    id = 11L,
                    description = "Cà phê sữa đá",
                    amountVnd = 29_000L,
                    yearMonth = "2026-12",
                    dayOfMonth = 23,
                    createdAt = 1_766_459_500_000L
                )
            ),
            suggestions = listOf(
                ExpenseSuggestionEntity(
                    id = 3L,
                    name = "Cơm sườn bì chả",
                    normalizedName = "com suon bi cha",
                    usageCount = 4,
                    lastAmountVnd = 45_000L,
                    lastUsedAt = 1_766_459_000_000L
                )
            )
        )

        val encoded = BackupJsonCodec.encode(snapshot)
        val decoded = BackupJsonCodec.decode(encoded)

        assertEquals(1, decoded.schemaVersion)
        assertEquals("1.0.0", decoded.appVersion)
        assertEquals(5_500_000L, decoded.settings.targetAmountVnd)
        assertEquals(AppThemeMode.DARK, decoded.settings.themeMode)
        assertEquals(2, decoded.expenses.size)
        assertEquals("Cơm sườn bì chả", decoded.expenses[0].description)
        assertEquals(45_000L, decoded.expenses[0].amountVnd)
        assertEquals(0L, decoded.expenses[0].id)
        assertEquals(1, decoded.suggestions.size)
        assertEquals(45_000L, decoded.suggestions[0].lastAmountVnd)
        assertEquals("com suon bi cha", decoded.suggestions[0].normalizedName)
    }

    @Test
    fun decode_rejectsUnsupportedSchemaVersionOrInvalidJson() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupJsonCodec.decode("not json")
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupJsonCodec.decode("""{"schemaVersion": 99, "expenses": []}""")
        }
        assertThrows(IllegalArgumentException::class.java) {
            BackupJsonCodec.decode(
                """{"schemaVersion": 1, "expenses": [{"description": "Test", "amountVnd": 1000, "yearMonth": "2026-02", "dayOfMonth": 31}]}"""
            )
        }
    }

    @Test
    fun decode_allowsMissingAppVersionForOlderBackups() {
        val decoded = BackupJsonCodec.decode("""{"schemaVersion": 1, "expenses": []}""")
        assertNull(decoded.appVersion)
    }
}
