package com.jay.sarisaripos.domain

import com.jay.sarisaripos.data.local.Product

data class CartLine(
    val productId: Long,
    val name: String,
    val priceCentavos: Long,
    val costCentavos: Long,
    val qty: Int,
) {
    val subtotalCentavos: Long get() = priceCentavos * qty
}

/** Immutable cart. Every operation returns a new Cart, which keeps it easy to test. */
data class Cart(val lines: List<CartLine> = emptyList()) {
    val isEmpty: Boolean get() = lines.isEmpty()
    val totalCentavos: Long get() = lines.sumOf { it.subtotalCentavos }
    val itemCount: Int get() = lines.sumOf { it.qty }

    fun add(p: Product): Cart =
        if (lines.any { it.productId == p.id }) increment(p.id)
        else copy(lines = lines + CartLine(p.id, p.name, p.priceCentavos, p.costCentavos, 1))

    fun increment(productId: Long): Cart =
        copy(lines = lines.map { if (it.productId == productId) it.copy(qty = it.qty + 1) else it })

    fun decrement(productId: Long): Cart =
        copy(lines = lines.mapNotNull {
            when {
                it.productId != productId -> it
                it.qty <= 1 -> null
                else -> it.copy(qty = it.qty - 1)
            }
        })

    fun remove(productId: Long): Cart = copy(lines = lines.filter { it.productId != productId })
}
