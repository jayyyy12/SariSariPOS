package com.jay.sarisaripos.data.repo

import com.jay.sarisaripos.data.local.Product
import com.jay.sarisaripos.data.local.ProductDao
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(private val dao: ProductDao) {
    fun observe(query: String): Flow<List<Product>> = dao.observe(query.trim())
    fun observeLowStock(): Flow<List<Product>> = dao.observeLowStock()
    suspend fun get(id: Long): Product? = dao.get(id)
    suspend fun add(product: Product): Long = dao.insert(product)
    suspend fun update(product: Product) = dao.update(product)
    suspend fun delete(product: Product) = dao.delete(product)
}
