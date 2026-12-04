package com.jay.sarisaripos.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR barcode = :query ORDER BY name COLLATE NOCASE")
    fun observe(query: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE stockQty <= lowStockThreshold ORDER BY stockQty, name COLLATE NOCASE")
    fun observeLowStock(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun get(id: Long): Product?

    /** Never goes below zero: owners often have inexact counts, so selling is never blocked. */
    @Query("UPDATE products SET stockQty = MAX(stockQty - :qty, 0) WHERE id = :id")
    suspend fun decrementStock(id: Long, qty: Int)

    @Insert suspend fun insert(product: Product): Long
    @Update suspend fun update(product: Product)
    @Delete suspend fun delete(product: Product)
}
