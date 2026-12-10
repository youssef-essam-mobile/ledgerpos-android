package com.youssef.ledgerpos.data.repository

import com.youssef.ledgerpos.data.local.SaleDao
import com.youssef.ledgerpos.data.local.SaleEntity
import com.youssef.ledgerpos.data.local.SaleLineEntity
import com.youssef.ledgerpos.domain.model.PaymentMethod
import com.youssef.ledgerpos.domain.model.Sale
import com.youssef.ledgerpos.domain.model.SaleLine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SalesRepositoryImpl(
    private val saleDao: SaleDao,
) : SalesRepository {

    override suspend fun record(sale: Sale) {
        saleDao.record(
            sale = SaleEntity(
                id = sale.id,
                subtotalMinor = sale.subtotalMinor,
                taxMinor = sale.taxMinor,
                totalMinor = sale.totalMinor,
                payment = sale.payment.name,
                cashReceivedMinor = sale.cashReceivedMinor,
                changeMinor = sale.changeMinor,
                createdAtEpochMillis = sale.createdAtEpochMillis,
            ),
            lines = sale.lines.map { line ->
                SaleLineEntity(
                    saleId = sale.id,
                    productId = line.productId,
                    name = line.name,
                    unitPriceMinor = line.unitPriceMinor,
                    quantity = line.quantity,
                )
            },
        )
    }

    override fun observeSales(): Flow<List<Sale>> = saleDao.observeSales().map { rows ->
        rows.map { row ->
            Sale(
                id = row.id,
                lines = emptyList(),
                subtotalMinor = row.subtotalMinor,
                taxMinor = row.taxMinor,
                totalMinor = row.totalMinor,
                payment = runCatching { PaymentMethod.valueOf(row.payment) }.getOrDefault(PaymentMethod.CASH),
                cashReceivedMinor = row.cashReceivedMinor,
                changeMinor = row.changeMinor,
                createdAtEpochMillis = row.createdAtEpochMillis,
            )
        }
    }

    override fun observeRevenueMinor(): Flow<Long> = saleDao.observeRevenue()

    suspend fun linesFor(saleId: String): List<SaleLine> = saleDao.linesFor(saleId).map { line ->
        SaleLine(
            productId = line.productId,
            name = line.name,
            unitPriceMinor = line.unitPriceMinor,
            quantity = line.quantity,
        )
    }
}
