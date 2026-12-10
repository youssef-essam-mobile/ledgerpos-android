package com.youssef.ledgerpos.data.repository

import com.youssef.ledgerpos.data.local.ProductDao
import com.youssef.ledgerpos.data.local.ProductEntity
import com.youssef.ledgerpos.data.remote.CatalogApi
import com.youssef.ledgerpos.domain.model.Product
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.math.roundToLong

class CatalogRepositoryImpl(
    private val productDao: ProductDao,
    private val api: CatalogApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : CatalogRepository {

    override fun observeProducts(query: String): Flow<List<Product>> {
        val source = if (query.isBlank()) productDao.observeAll() else productDao.search(query.trim())
        return source.map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun refresh(): SyncResult = withContext(ioDispatcher) {
        try {
            val response = api.products()
            val entities = response.products.map { dto ->
                ProductEntity(
                    id = "p-${dto.id}",
                    name = dto.title,
                    priceMinor = (dto.price * 100).roundToLong(),
                    category = dto.category,
                    stock = if (dto.stock > 0) dto.stock else DEFAULT_STOCK,
                    barcode = dto.sku,
                )
            }
            if (entities.isNotEmpty()) productDao.upsertAll(entities)
            SyncResult.Success(entities.size)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (failure: Exception) {
            SyncResult.Failure(failure.message ?: "Could not reach the catalogue service")
        }
    }

    override suspend fun decrementStock(productId: String, quantity: Int): Boolean =
        withContext(ioDispatcher) { productDao.decrementStock(productId, quantity) > 0 }

    private fun ProductEntity.toDomain() = Product(
        id = id,
        name = name,
        priceMinor = priceMinor,
        category = category,
        stock = stock,
        barcode = barcode,
    )

    private companion object {
        const val DEFAULT_STOCK = 20
    }
}
