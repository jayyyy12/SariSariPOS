package com.jay.sarisaripos.data.local

/** Query result shapes (not tables). Column aliases in SaleDao must match these names. */
data class SalesTotals(val totalCentavos: Long, val txCount: Int)
data class ItemTotals(val profitCentavos: Long, val itemsSold: Int)
data class TopItem(val name: String, val qty: Int, val revenueCentavos: Long)
