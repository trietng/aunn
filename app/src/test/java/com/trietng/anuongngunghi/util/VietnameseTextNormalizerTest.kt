package com.trietng.anuongngunghi.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VietnameseTextNormalizerTest {

    @Test
    fun normalize_stripsVietnameseDiacriticsAndLowercases() {
        assertEquals("com suon", VietnameseTextNormalizer.normalize("Cơm sườn"))
        assertEquals("do uong", VietnameseTextNormalizer.normalize("Đồ uống"))
        assertEquals("pho bo dac biet", VietnameseTextNormalizer.normalize("  Phở   bò đặc biệt "))
    }

    @Test
    fun normalize_allowsMatchingWithAndWithoutDiacritics() {
        val stored = VietnameseTextNormalizer.normalize("cơm sườn")
        val queryWithDiacritics = VietnameseTextNormalizer.normalize("cơm")
        val queryWithoutDiacritics = VietnameseTextNormalizer.normalize("com")
        val querySubstring = VietnameseTextNormalizer.normalize("suon")

        assertTrue(stored.contains(queryWithDiacritics))
        assertTrue(stored.contains(queryWithoutDiacritics))
        assertTrue(stored.contains(querySubstring))
    }
}
