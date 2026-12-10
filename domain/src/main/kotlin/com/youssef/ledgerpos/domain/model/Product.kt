package com.youssef.ledgerpos.domain.model

data class Product(
    val id: String,
    val name: String,
    val priceMinor: Long,
    val category: String,
    val stock: Int,
    val barcode: String? = null,
)
