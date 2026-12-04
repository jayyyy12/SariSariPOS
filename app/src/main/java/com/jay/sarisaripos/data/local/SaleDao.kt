package com.jay.sarisaripos.data.local

import androidx.room.Dao
import androidx.room.Insert

@Dao
interface SaleDao {
    @Insert suspend fun insertSale(sale: Sale): Long
    @Insert suspend fun insertItems(items: List<SaleItem>)
}
