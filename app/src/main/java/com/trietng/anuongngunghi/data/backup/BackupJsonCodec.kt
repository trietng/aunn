package com.trietng.anuongngunghi.data.backup

import com.trietng.anuongngunghi.data.local.ExpenseEntity
import com.trietng.anuongngunghi.data.local.ExpenseSuggestionEntity
import com.trietng.anuongngunghi.data.preferences.AppThemeMode
import com.trietng.anuongngunghi.data.preferences.SettingsDataStore
import com.trietng.anuongngunghi.util.VietnameseTextNormalizer
import java.time.YearMonth
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

object BackupJsonCodec {
    const val CURRENT_SCHEMA_VERSION = 1

    fun encode(snapshot: BackupSnapshot): String {
        val root = JSONObject()
        root.put("schemaVersion", snapshot.schemaVersion)
        if (!snapshot.appVersion.isNullOrBlank()) {
            root.put("appVersion", snapshot.appVersion)
        }
        root.put("exportedAt", snapshot.exportedAt)

        val settingsObj = JSONObject()
        settingsObj.put("targetAmountVnd", snapshot.settings.targetAmountVnd)
        settingsObj.put("themeMode", snapshot.settings.themeMode.name)
        root.put("settings", settingsObj)

        val expensesArr = JSONArray()
        snapshot.expenses.forEach { expense ->
            val obj = JSONObject()
            obj.put("description", expense.description)
            obj.put("amountVnd", expense.amountVnd)
            obj.put("yearMonth", expense.yearMonth)
            obj.put("dayOfMonth", expense.dayOfMonth)
            obj.put("createdAt", expense.createdAt)
            expensesArr.put(obj)
        }
        root.put("expenses", expensesArr)

        val suggestionsArr = JSONArray()
        snapshot.suggestions.forEach { suggestion ->
            val obj = JSONObject()
            obj.put("name", suggestion.name)
            obj.put("normalizedName", suggestion.normalizedName)
            obj.put("usageCount", suggestion.usageCount)
            obj.put("lastAmountVnd", suggestion.lastAmountVnd)
            obj.put("lastUsedAt", suggestion.lastUsedAt)
            suggestionsArr.put(obj)
        }
        root.put("suggestions", suggestionsArr)

        return root.toString(2)
    }

    fun decode(rawJson: String): BackupSnapshot {
        val root = try {
            JSONObject(rawJson)
        } catch (e: JSONException) {
            throw IllegalArgumentException("Invalid JSON backup file", e)
        }

        if (!root.has("schemaVersion")) {
            throw IllegalArgumentException("Missing schemaVersion in backup")
        }
        val schemaVersion = root.optInt("schemaVersion", -1)
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            throw IllegalArgumentException("Unsupported backup schemaVersion: $schemaVersion")
        }

        val now = System.currentTimeMillis()
        val appVersion = root.optString("appVersion", "").ifBlank { null }
        val exportedAt = root.optLong("exportedAt", now)

        val settingsObj = root.optJSONObject("settings")
        val targetAmount = settingsObj
            ?.optLong("targetAmountVnd", SettingsDataStore.DEFAULT_TARGET_AMOUNT)
            ?: SettingsDataStore.DEFAULT_TARGET_AMOUNT
        if (targetAmount < 0L) {
            throw IllegalArgumentException("Invalid negative targetAmountVnd")
        }
        val themeMode = AppThemeMode.fromKey(settingsObj?.optString("themeMode", ""))

        val expensesArr = root.optJSONArray("expenses")
            ?: throw IllegalArgumentException("Missing expenses array in backup")
        val expenses = mutableListOf<ExpenseEntity>()
        for (i in 0 until expensesArr.length()) {
            val obj = expensesArr.optJSONObject(i)
                ?: throw IllegalArgumentException("Invalid expense entry at index $i")
            val description = obj.optString("description", "").trim()
            if (description.isEmpty()) {
                throw IllegalArgumentException("Blank expense description at index $i")
            }
            val amountVnd = obj.optLong("amountVnd", -1L)
            if (amountVnd <= 0L) {
                throw IllegalArgumentException("Invalid expense amount at index $i")
            }
            val yearMonthStr = obj.optString("yearMonth", "")
            val parsedYearMonth = try {
                YearMonth.parse(yearMonthStr)
            } catch (e: Exception) {
                throw IllegalArgumentException("Invalid yearMonth '$yearMonthStr' at index $i", e)
            }
            val dayOfMonth = obj.optInt("dayOfMonth", -1)
            if (dayOfMonth !in 1..parsedYearMonth.lengthOfMonth()) {
                throw IllegalArgumentException("Invalid dayOfMonth $dayOfMonth for $yearMonthStr")
            }
            val createdAt = obj.optLong("createdAt", now)
            expenses.add(
                ExpenseEntity(
                    id = 0L,
                    description = description,
                    amountVnd = amountVnd,
                    yearMonth = parsedYearMonth.toString(),
                    dayOfMonth = dayOfMonth,
                    createdAt = createdAt
                )
            )
        }

        val suggestionsArr = root.optJSONArray("suggestions") ?: JSONArray()
        val dedupedSuggestions = LinkedHashMap<String, ExpenseSuggestionEntity>()
        for (i in 0 until suggestionsArr.length()) {
            val obj = suggestionsArr.optJSONObject(i)
                ?: throw IllegalArgumentException("Invalid suggestion entry at index $i")
            val name = obj.optString("name", "").trim()
            if (name.isEmpty()) continue
            val rawNormalized = obj.optString("normalizedName", "").trim()
            val normalizedName = if (rawNormalized.isNotEmpty()) {
                VietnameseTextNormalizer.normalize(rawNormalized)
            } else {
                VietnameseTextNormalizer.normalize(name)
            }
            if (normalizedName.isEmpty()) continue
            val usageCount = obj.optInt("usageCount", 1).coerceAtLeast(1)
            val lastAmountVnd = obj.optLong("lastAmountVnd", 0L).coerceAtLeast(0L)
            val lastUsedAt = obj.optLong("lastUsedAt", now)
            val candidate = ExpenseSuggestionEntity(
                id = 0L,
                name = name,
                normalizedName = normalizedName,
                usageCount = usageCount,
                lastAmountVnd = lastAmountVnd,
                lastUsedAt = lastUsedAt
            )
            val existing = dedupedSuggestions[normalizedName]
            if (existing == null || candidate.lastUsedAt >= existing.lastUsedAt) {
                dedupedSuggestions[normalizedName] = candidate
            }
        }

        return BackupSnapshot(
            schemaVersion = schemaVersion,
            appVersion = appVersion,
            exportedAt = exportedAt,
            settings = BackupSettings(
                targetAmountVnd = targetAmount,
                themeMode = themeMode
            ),
            expenses = expenses,
            suggestions = dedupedSuggestions.values.toList()
        )
    }
}
