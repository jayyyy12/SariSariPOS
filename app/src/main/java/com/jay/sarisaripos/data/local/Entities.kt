package com.jay.sarisaripos.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "products", indices = [Index(value = ["barcode"], unique = true)])
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val barcode: String? = null,
    val costCentavos: Long,
    val priceCentavos: Long,
    val stockQty: Int,
    val unit: String = "pc",
    val lowStockThreshold: Int = 5,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val isLowStock: Boolean get() = stockQty <= lowStockThreshold
}

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val totalCentavos: Long,
    val paymentType: String = "CASH", // CASH or UTANG (step 6)
    val customerId: Long? = null,
)

/** Snapshot of the product at time of sale, so history survives product edits/deletes. */
@Entity(
    tableName = "sale_items",
    foreignKeys = [ForeignKey(Sale::class, ["id"], ["saleId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("saleId")],
)
data class SaleItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val productId: Long?,
    val productName: String,
    val qty: Int,
    val priceCentavos: Long,
    val costCentavos: Long,
)
