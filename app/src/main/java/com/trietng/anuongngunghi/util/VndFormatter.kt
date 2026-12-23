package com.trietng.anuongngunghi.util

import java.text.NumberFormat
import java.util.Locale

object VndFormatter {
    const val UNIT_THOUSAND: Long = 1_000L

    /** All standard Vietnamese banknote denominations in VND. */
    val VND_NOTES: List<Long> = listOf(
        1_000L,
        2_000L,
        5_000L,
        10_000L,
        20_000L,
        50_000L,
        100_000L,
        200_000L,
        500_000L
    )

    /**
     * Converts a hand-entered shorthand string (where 1 = 1,000 VND) into full VND.
     * Non-digit characters are ignored.
     */
    fun parseThousandsToVnd(shorthandInput: String): Long {
        val digits = shorthandInput.filter { it.isDigit() }
        if (digits.isEmpty()) return 0L
        val thousands = digits.take(9).toLongOrNull() ?: 0L
        return thousands * UNIT_THOUSAND
    }

    /**
     * Converts full VND into shorthand thousands text (e.g. 35_000L -> "35", 0L -> "").
     */
    fun vndToThousandsText(amountVnd: Long): String {
        val thousands = amountVnd / UNIT_THOUSAND
        return if (thousands <= 0L) "" else thousands.toString()
    }

    /**
     * Computes "to pay" = targetAmount - monthlyTotal.
     */
    fun calculateToPay(targetAmount: Long, monthlyTotal: Long): Long {
        return targetAmount - monthlyTotal
    }

    /**
     * Formats full VND with locale grouping separators and the ₫ symbol.
     */
    fun formatVnd(amountVnd: Long, locale: Locale = Locale.getDefault()): String {
        val formatter = NumberFormat.getIntegerInstance(locale)
        return "${formatter.format(amountVnd)} ₫"
    }

    /**
     * Formats full VND compactly for suggestion chips (e.g. 45_000 -> "45k", 1_500_000 -> "1,500k").
     * Falls back to full VND formatting if not an exact multiple of 1,000.
     */
    fun formatCompactVnd(amountVnd: Long, locale: Locale = Locale.getDefault()): String {
        if (amountVnd >= UNIT_THOUSAND && amountVnd % UNIT_THOUSAND == 0L) {
            val thousands = amountVnd / UNIT_THOUSAND
            return "${NumberFormat.getIntegerInstance(locale).format(thousands)}k"
        }
        return formatVnd(amountVnd, locale)
    }

    /**
     * Formats a banknote label (e.g. "50,000" or "50.000").
     */
    fun formatNoteLabel(noteVnd: Long, locale: Locale = Locale.getDefault()): String {
        return NumberFormat.getIntegerInstance(locale).format(noteVnd)
    }
}
