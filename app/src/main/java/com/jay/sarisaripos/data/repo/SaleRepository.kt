package com.jay.sarisaripos.data.repo

import androidx.room.withTransaction
import com.jay.sarisaripos.data.local.AppDatabase
import com.jay.sarisaripos.data.local.ProductDao
import com.jay.sarisaripos.data.local.Sale
import com.jay.sarisaripos.data.local.SaleDao
import com.jay.sarisaripos.data.local.SaleItem
import com.jay.sarisaripos.domain.Cart
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaleRepository @Inject constructor(
    private val db: AppDatabase,
    private val saleDao: SaleDao,
    private val productDao: ProductDao,
) {
    /** Saves the sale and deducts stock in one transaction: either everything happens or nothing. */
    suspend fun checkout(cart: Cart, paymentType: String = "CASH"): Long = db.withTransaction {
        val saleId = saleDao.insertSale(Sale(totalCentavos = cart.totalCentavos, paymentType = paymentType))
        saleDao.insertItems(
            cart.lines.map {
                SaleItem(
                    saleId = saleId,
                    productId = it.productId,
                    productName = it.name,
                    qty = it.qty,
                    priceCentavos = it.priceCentavos,
                    costCentavos = it.costCentavos,
                )
            }
        )
        cart.lines.forEach { productDao.decrementStock(it.productId, it.qty) }
        saleId
    }
}
