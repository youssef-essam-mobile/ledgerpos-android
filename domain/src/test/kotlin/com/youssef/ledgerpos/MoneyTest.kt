package com.youssef.ledgerpos

import com.youssef.ledgerpos.core.Money
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun `formats minor units with thousands separator and two decimals`() {
        assertEquals("E£0.00", Money.format(0))
        assertEquals("E£0.05", Money.format(5))
        assertEquals("E£12.30", Money.format(1230))
        assertEquals("E£1,234.50", Money.format(123450))
        assertEquals("E£1,000,000.00", Money.format(100000000))
    }

    @Test
    fun `formats negative amounts with a leading minus`() {
        assertEquals("-E£25.75", Money.format(-2575))
    }

    @Test
    fun `parses plain and grouped amounts`() {
        assertEquals(1230L, Money.parse("12.30"))
        assertEquals(1230L, Money.parse("12.3"))
        assertEquals(1200L, Money.parse("12"))
        assertEquals(123450L, Money.parse("1,234.50"))
        assertEquals(100L, Money.parse(" 1.00 "))
    }

    @Test
    fun `rejects values that are not money`() {
        assertNull(Money.parse(""))
        assertNull(Money.parse("abc"))
        assertNull(Money.parse("1.2.3"))
        assertNull(Money.parse("1.234"))
    }

    @Test
    fun `rounds vat to the nearest piastre`() {
        assertEquals(14L, Money.taxOn(100, 14))
        assertEquals(7L, Money.taxOn(50, 14))
        assertEquals(0L, Money.taxOn(0, 14))
        assertEquals(1400L, Money.taxOn(10000, 14))
        // 3 piastres at 14% is 0.42 -> rounds to 0
        assertEquals(0L, Money.taxOn(3, 14))
        // 7 piastres at 14% is 0.98 -> rounds to 1
        assertEquals(1L, Money.taxOn(7, 14))
    }
}
