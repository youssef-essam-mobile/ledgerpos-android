package com.youssef.ledgerpos.domain.model

enum class PaymentMethod(val label: String) { CASH("Cash"), CARD("Card") }

data class SaleLine(
    val productId: String,
    val name: String,
    val unitPriceMinor: Long,
    val quantity: Int,
) {
    val lineTotalMinor: Long get() = unitPriceMinor * quantity
}

data class Sale(
    val id: String,
    val lines: List<SaleLine>,
    val subtotalMinor: Long,
    val taxMinor: Long,
    val totalMinor: Long,
    val payment: PaymentMethod,
    val cashReceivedMinor: Long,
    val changeMinor: Long,
    val createdAtEpochMillis: Long,
) {
    val itemCount: Int get() = lines.sumOf { it.quantity }
}
