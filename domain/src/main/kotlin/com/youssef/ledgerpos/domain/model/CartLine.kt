package com.youssef.ledgerpos.domain.model

data class CartLine(
    val productId: String,
    val name: String,
    val unitPriceMinor: Long,
    val quantity: Int,
) {
    val lineTotalMinor: Long get() = unitPriceMinor * quantity
}
