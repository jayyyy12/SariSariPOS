package com.jay.sarisaripos.data.repo

import com.jay.sarisaripos.data.local.ItemTotals
import com.jay.sarisaripos.data.local.SaleDao
import com.jay.sarisaripos.data.local.SalesTotals
import com.jay.sarisaripos.data.local.TopItem
import com.jay.sarisaripos.domain.TimeRange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

data class Report(val totals: SalesTotals, val items: ItemTotals, val top: List<TopItem>)

@Singleton
class ReportRepository @Inject constructor(private val saleDao: SaleDao) {
    /** Live report: updates automatically whenever a sale is saved. */
    fun observe(range: TimeRange, topLimit: Int = 5): Flow<Report> = combine(
        saleDao.observeTotals(range.fromMillis, range.toMillis),
        saleDao.observeItemTotals(range.fromMillis, range.toMillis),
        saleDao.observeTopItems(range.fromMillis, range.toMillis, topLimit),
    ) { totals, items, top -> Report(totals, items, top) }
}
