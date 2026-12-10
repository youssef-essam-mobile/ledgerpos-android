package com.youssef.ledgerpos.data.repository

import com.youssef.ledgerpos.domain.model.Sale
import kotlinx.coroutines.flow.Flow

interface SalesRepository {
    suspend fun record(sale: Sale)
    fun observeSales(): Flow<List<Sale>>
    fun observeRevenueMinor(): Flow<Long>
}
