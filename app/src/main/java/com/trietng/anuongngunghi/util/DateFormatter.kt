package com.trietng.anuongngunghi.util

import java.time.Month
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

object DateFormatter {
    /**
     * Formats YearMonth cleanly for Vietnamese ("Tháng 12, 2026") and English ("December 2026").
     * Falls back to English for other OS locales to match the app's string resource fallback.
     */
    fun formatYearMonth(yearMonth: YearMonth, locale: Locale): String {
        return if (locale.language.equals("vi", ignoreCase = true)) {
            "Tháng ${yearMonth.monthValue}, ${yearMonth.year}"
        } else {
            yearMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
        }
    }

    /**
     * Formats a compact month label for the 3x4 month picker grid ("Thg 12" in VI, "Dec" in EN).
     */
    fun formatShortMonth(month: Int, locale: Locale): String {
        return if (locale.language.equals("vi", ignoreCase = true)) {
            "Thg $month"
        } else {
            Month.of(month).getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
        }
    }
}
