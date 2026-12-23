package com.trietng.anuongngunghi.util

import java.text.Normalizer
import java.util.Locale

object VietnameseTextNormalizer {
    private val COMBINING_MARKS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    /**
     * Normalizes Vietnamese and English text for diacritic-insensitive, case-insensitive matching.
     * Example: "Cơm sườn" -> "com suon", "Đồ uống" -> "do uong".
     */
    fun normalize(input: String): String {
        val trimmed = input.trim().replace(MULTI_SPACE_REGEX, " ")
        if (trimmed.isEmpty()) return ""
        val replacedD = trimmed
            .replace('đ', 'd')
            .replace('Đ', 'd')
        val decomposed = Normalizer.normalize(replacedD, Normalizer.Form.NFD)
        return COMBINING_MARKS_REGEX.replace(decomposed, "")
            .lowercase(Locale.ROOT)
    }
}
