package com.youssef.ledgerpos

import com.youssef.ledgerpos.domain.CheckoutException
import com.youssef.ledgerpos.domain.CheckoutUseCase
import com.youssef.ledgerpos.domain.model.CartLine
import com.youssef.ledgerpos.domain.model.PaymentMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class CheckoutUseCaseTest {

    private val checkout = CheckoutUseCase(
        taxRatePercent = 14,
        idGenerator = { "sale-test" },
        clock = { 1_700_000_000_000L },
    )

    private val cart = listOf(
        CartLine("p-1", "Coffee beans 250g", 18_500, 2),
        CartLine("p-2", "Milk 1L", 3_250, 1),
    )

    @Test
    fun `totals add vat on top of the subtotal`() {
        val totals = checkout.totals(cart)
        assertEquals(40_250L, totals.subtotalMinor)
        assertEquals(5_635L, totals.taxMinor)
        assertEquals(45_885L, totals.totalMinor)
        assertEquals(3, totals.itemCount)
    }

    @Test
    fun `cash sale records the change`() {
        val sale = checkout.checkout(cart, PaymentMethod.CASH, cashReceivedMinor = 50_000)
        assertEquals(45_885L, sale.totalMinor)
        assertEquals(4_115L, sale.changeMinor)
        assertEquals(50_000L, sale.cashReceivedMinor)
        assertEquals("sale-test", sale.id)
        assertEquals(1_700_000_000_000L, sale.createdAtEpochMillis)
        assertEquals(3, sale.itemCount)
    }

    @Test
    fun `card sale needs no cash and has no change`() {
        val sale = checkout.checkout(cart, PaymentMethod.CARD)
        assertEquals(0L, sale.changeMinor)
        assertEquals(sale.totalMinor, sale.cashReceivedMinor)
    }

    @Test
    fun `cash that does not cover the total is refused`() {
        try {
            checkout.checkout(cart, PaymentMethod.CASH, cashReceivedMinor = 10_000)
            fail("Expected the sale to be refused")
        } catch (expected: CheckoutException) {
            assertTrue(expected.message!!.contains("does not cover"))
        }
    }

    @Test
    fun `an empty cart cannot be sold`() {
        try {
            checkout.checkout(emptyList(), PaymentMethod.CARD)
            fail("Expected the sale to be refused")
        } catch (expected: CheckoutException) {
            assertEquals("The cart is empty", expected.message)
        }
    }

    @Test
    fun `a zero quantity line is refused`() {
        try {
            checkout.checkout(listOf(CartLine("p-1", "Coffee", 18_500, 0)), PaymentMethod.CARD)
            fail("Expected the sale to be refused")
        } catch (expected: CheckoutException) {
            assertTrue(expected.message!!.contains("at least one item"))
        }
    }
}
