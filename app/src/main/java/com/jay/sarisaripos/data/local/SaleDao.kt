package com.jay.sarisaripos.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaleDao {
    @Insert suspend fun insertSale(sale: Sale): Long
    @Insert suspend fun insertItems(items: List<SaleItem>)

    @Query("SELECT COALESCE(SUM(totalCentavos), 0) AS totalCentavos, COUNT(*) AS txCount FROM sales WHERE timestamp >= :from AND timestamp < :to")
    fun observeTotals(from: Long, to: Long): Flow<SalesTotals>

    @Query("""
        SELECT COALESCE(SUM((si.priceCentavos - si.costCentavos) * si.qty), 0) AS profitCentavos,
               COALESCE(SUM(si.qty), 0) AS itemsSold
        FROM sale_items si INNER JOIN sales s ON s.id = si.saleId
        WHERE s.timestamp >= :from AND s.timestamp < :to
    """)
    fun observeItemTotals(from: Long, to: Long): Flow<ItemTotals>

    @Query("""
        SELECT si.productName AS name, SUM(si.qty) AS qty, SUM(si.priceCentavos * si.qty) AS revenueCentavos
        FROM sale_items si INNER JOIN sales s ON s.id = si.saleId
        WHERE s.timestamp >= :from AND s.timestamp < :to
        GROUP BY si.productName
        ORDER BY qty DESC, revenueCentavos DESC
        LIMIT :limit
    """)
    fun observeTopItems(from: Long, to: Long, limit: Int): Flow<List<TopItem>>
}
