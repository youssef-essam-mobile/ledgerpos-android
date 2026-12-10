package com.youssef.ledgerpos.domain

import com.youssef.ledgerpos.domain.model.CartLine
import com.youssef.ledgerpos.domain.model.Product

/**
 * The cart as an immutable value. Every tap on the till produces a new session, which makes the
 * till state trivial to test and impossible to mutate from two places at once.
 */
data class CartSession(val lines: List<CartLine> = emptyList()) {

    val itemCount: Int get() = lines.sumOf { it.quantity }

    val isEmpty: Boolean get() = lines.isEmpty()

    fun add(product: Product, quantity: Int = 1): CartSession {
        require(quantity > 0) { "Quantity must be positive" }
        val existing = lines.firstOrNull { it.productId == product.id }
        return if (existing == null) {
            copy(
                lines = lines + CartLine(
                    productId = product.id,
                    name = product.name,
                    unitPriceMinor = product.priceMinor,
                    quantity = quantity,
                ),
            )
        } else {
            copy(
                lines = lines.map {
                    if (it.productId == product.id) it.copy(quantity = it.quantity + quantity) else it
                },
            )
        }
    }

    fun increment(productId: String): CartSession = copy(
        lines = lines.map {
            if (it.productId == productId) it.copy(quantity = it.quantity + 1) else it
        },
    )

    fun decrement(productId: String): CartSession = copy(
        lines = lines.mapNotNull {
            when {
                it.productId != productId -> it
                it.quantity > 1 -> it.copy(quantity = it.quantity - 1)
                else -> null
            }
        },
    )

    fun remove(productId: String): CartSession =
        copy(lines = lines.filterNot { it.productId == productId })

    fun cleared(): CartSession = CartSession()
}
