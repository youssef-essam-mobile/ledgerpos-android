package com.youssef.ledgerpos.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * The shop's catalogue lives on a server; this app treats it as the upstream source and keeps
 * Room as the local source of truth so the till works when the connection drops.
 */
interface CatalogApi {
    @GET("products")
    suspend fun products(@Query("limit") limit: Int = 30): CatalogResponse
}

@Serializable
data class CatalogResponse(
    val products: List<CatalogProductDto> = emptyList(),
)

@Serializable
data class CatalogProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val category: String = "general",
    val stock: Int = 0,
    @SerialName("sku") val sku: String? = null,
)
