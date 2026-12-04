package com.jay.sarisaripos.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [Product::class, Sale::class, SaleItem::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun saleDao(): SaleDao
}
