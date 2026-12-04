package com.jay.sarisaripos

import com.jay.sarisaripos.data.local.Product
import com.jay.sarisaripos.domain.Cart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CartTest {
    private val coke = Product(id = 1, name = "Coke", costCentavos = 1000, priceCentavos = 1500, stockQty = 10)
    private val chips = Product(id = 2, name = "Chips", costCentavos = 500, priceCentavos = 800, stockQty = 10)

    @Test fun addingSameProductTwiceIncreasesQty() {
        val cart = Cart().add(coke).add(coke)
        assertEquals(1, cart.lines.size)
        assertEquals(2, cart.lines[0].qty)
        assertEquals(3000L, cart.totalCentavos)
    }

    @Test fun totalsAcrossProducts() {
        val cart = Cart().add(coke).add(chips).add(chips)
        assertEquals(1500L + 1600L, cart.totalCentavos)
        assertEquals(3, cart.itemCount)
    }

    @Test fun decrementToZeroRemovesLine() {
        val cart = Cart().add(coke).decrement(1)
        assertTrue(cart.isEmpty)
    }

    @Test fun removeDropsWholeLine() {
        val cart = Cart().add(coke).add(coke).add(chips).remove(1)
        assertEquals(listOf(2L), cart.lines.map { it.productId })
    }
}
