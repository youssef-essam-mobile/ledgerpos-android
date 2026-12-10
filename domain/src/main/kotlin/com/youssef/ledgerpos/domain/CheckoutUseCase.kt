package com.youssef.ledgerpos.domain

import com.youssef.ledgerpos.core.Money
import com.youssef.ledgerpos.domain.model.CartLine
import com.youssef.ledgerpos.domain.model.PaymentMethod
import com.youssef.ledgerpos.domain.model.Sale
import com.youssef.ledgerpos.domain.model.SaleLine
import javax.inject.Inject

class CheckoutException(message: String) : IllegalArgumentException(message)

data class CartTotals(
    val subtotalMinor: Long,
    val taxMinor: Long,
    val totalMinor: Long,
    val itemCount: Int,
)

/**
 * Turns a cart into a sale: validates the cart, works out VAT and change, and refuses a cash
 * payment that does not cover the total. Pure logic, no Android, no database, so the till rules
 * are unit tested directly.
 */
class CheckoutUseCase @Inject constructor(
    private val taxRatePercent: Int,
    private val idGenerator: () -> String = { "sale-" + System.currentTimeMillis() },
    private val clock: () -> Long = { System.currentTimeMillis() },
) {

    /** Live totals for the till screen, so the cashier sees VAT before the sale is committed. */
    fun totals(cart: List<CartLine>): CartTotals {
        val subtotal = cart.sumOf { it.lineTotalMinor }
        val tax = Money.taxOn(subtotal, taxRatePercent)
        return CartTotals(
            subtotalMinor = subtotal,
            taxMinor = tax,
            totalMinor = subtotal + tax,
            itemCount = cart.sumOf { it.quantity },
        )
    }

    fun checkout(cart: List<CartLine>, payment: PaymentMethod, cashReceivedMinor: Long = 0L): Sale {
        if (cart.isEmpty()) throw CheckoutException("The cart is empty")
        if (cart.any { it.quantity <= 0 }) throw CheckoutException("Every line needs at least one item")

        val lines = cart.map {
            SaleLine(
                productId = it.productId,
                name = it.name,
                unitPriceMinor = it.unitPriceMinor,
                quantity = it.quantity,
            )
        }
        val subtotal = lines.sumOf { it.lineTotalMinor }
        val tax = Money.taxOn(subtotal, taxRatePercent)
        val total = subtotal + tax

        val change = when (payment) {
            PaymentMethod.CASH -> {
                if (cashReceivedMinor < total) {
                    throw CheckoutException("Cash received does not cover ${Money.format(total)}")
                }
                cashReceivedMinor - total
            }

            PaymentMethod.CARD -> 0L
        }

        return Sale(
            id = idGenerator(),
            lines = lines,
            subtotalMinor = subtotal,
            taxMinor = tax,
            totalMinor = total,
            payment = payment,
            cashReceivedMinor = if (payment == PaymentMethod.CASH) cashReceivedMinor else total,
            changeMinor = change,
            createdAtEpochMillis = clock(),
        )
    }
}
