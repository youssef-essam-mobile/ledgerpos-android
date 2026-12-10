package com.youssef.ledgerpos.data.repository

import com.youssef.ledgerpos.domain.model.Product
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeProducts(query: String = ""): Flow<List<Product>>
    suspend fun refresh(): SyncResult
    suspend fun decrementStock(productId: String, quantity: Int): Boolean
}

sealed interface SyncResult {
    data class Success(val imported: Int) : SyncResult
    data class Failure(val reason: String) : SyncResult
}
