package com.youssef.ledgerpos.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val priceMinor: Long,
    val category: String,
    val stock: Int,
    val barcode: String?,
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey val id: String,
    val subtotalMinor: Long,
    val taxMinor: Long,
    val totalMinor: Long,
    val payment: String,
    val cashReceivedMinor: Long,
    val changeMinor: Long,
    val createdAtEpochMillis: Long,
)

@Entity(tableName = "sale_lines", primaryKeys = ["saleId", "productId"])
data class SaleLineEntity(
    val saleId: String,
    val productId: String,
    val name: String,
    val unitPriceMinor: Long,
    val quantity: Int,
)
