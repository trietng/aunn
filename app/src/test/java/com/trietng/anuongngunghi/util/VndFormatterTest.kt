package com.trietng.anuongngunghi.util

import org.junit.Assert.assertEquals
import org.junit.Test

class VndFormatterTest {

    @Test
    fun parseThousandsToVnd_treatsOneAsOneThousand() {
        assertEquals(0L, VndFormatter.parseThousandsToVnd(""))
        assertEquals(1_000L, VndFormatter.parseThousandsToVnd("1"))
        assertEquals(35_000L, VndFormatter.parseThousandsToVnd("35"))
        assertEquals(4_000_000L, VndFormatter.parseThousandsToVnd("4000"))
    }

    @Test
    fun vndToThousandsText_dropsLastThreeDigits() {
        assertEquals("", VndFormatter.vndToThousandsText(0L))
        assertEquals("1", VndFormatter.vndToThousandsText(1_000L))
        assertEquals("35", VndFormatter.vndToThousandsText(35_000L))
        assertEquals("4000", VndFormatter.vndToThousandsText(4_000_000L))
    }

    @Test
    fun vndNotes_containsAllNineStandardBanknotes() {
        assertEquals(
            listOf(1_000L, 2_000L, 5_000L, 10_000L, 20_000L, 50_000L, 100_000L, 200_000L, 500_000L),
            VndFormatter.VND_NOTES
        )
    }

    @Test
    fun calculateToPay_returnsTargetMinusTotal() {
        assertEquals(4_000_000L, VndFormatter.calculateToPay(4_000_000L, 0L))
        assertEquals(2_750_000L, VndFormatter.calculateToPay(4_000_000L, 1_250_000L))
        assertEquals(-200_000L, VndFormatter.calculateToPay(4_000_000L, 4_200_000L))
    }
}
