package com.youssef.ledgerpos

import com.youssef.ledgerpos.domain.CartSession
import com.youssef.ledgerpos.domain.model.Product
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartSessionTest {

    private val coffee = Product("p-1", "Coffee beans 250g", 18_500, "grocery", 12)
    private val milk = Product("p-2", "Milk 1L", 3_250, "grocery", 40)

    @Test
    fun `adding the same product merges the quantity instead of duplicating the line`() {
        val cart = CartSession().add(coffee).add(coffee)
        assertEquals(1, cart.lines.size)
        assertEquals(2, cart.lines.single().quantity)
        assertEquals(37_000L, cart.lines.single().lineTotalMinor)
    }

    @Test
    fun `adding a second product keeps both lines`() {
        val cart = CartSession().add(coffee).add(milk)
        assertEquals(2, cart.lines.size)
        assertEquals(2, cart.itemCount)
    }

    @Test
    fun `decrementing the last unit removes the line`() {
        val cart = CartSession().add(milk).decrement(milk.id)
        assertTrue(cart.isEmpty)
        assertEquals(0, cart.itemCount)
    }

    @Test
    fun `decrementing keeps the line while quantity is above one`() {
        val cart = CartSession().add(milk).add(milk).decrement(milk.id)
        assertEquals(1, cart.lines.size)
        assertEquals(1, cart.lines.single().quantity)
    }

    @Test
    fun `increment on an unknown product changes nothing`() {
        val cart = CartSession().add(milk).increment("missing")
        assertEquals(1, cart.lines.single().quantity)
    }

    @Test
    fun `cleared cart is empty`() {
        assertTrue(CartSession().add(milk).add(coffee).cleared().isEmpty)
    }
}
