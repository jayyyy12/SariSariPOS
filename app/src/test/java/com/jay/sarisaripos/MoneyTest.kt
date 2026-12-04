package com.jay.sarisaripos

import com.jay.sarisaripos.util.formatPeso
import com.jay.sarisaripos.util.parsePesoToCentavos
import com.jay.sarisaripos.util.priceWithMarkup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {
    @Test fun formats() {
        assertEquals("₱125.50", formatPeso(12550))
        assertEquals("₱1,000.00", formatPeso(100000))
    }
    @Test fun parses() {
        assertEquals(12550L, parsePesoToCentavos("125.5"))
        assertEquals(100000L, parsePesoToCentavos("1,000"))
        assertNull(parsePesoToCentavos(""))
        assertNull(parsePesoToCentavos("abc"))
        assertNull(parsePesoToCentavos("-5"))
    }
    @Test fun markup() {
        assertEquals(1200L, priceWithMarkup(1000, 20.0))
    }
}
