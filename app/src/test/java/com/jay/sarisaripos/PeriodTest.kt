package com.jay.sarisaripos

import com.jay.sarisaripos.domain.Period
import com.jay.sarisaripos.domain.rangeFor
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class PeriodTest {
    private val utc = TimeZone.getTimeZone("UTC")
    private val day = 24L * 60 * 60 * 1000

    // 2026-12-04 15:30 UTC
    private val now = Calendar.getInstance(utc).apply {
        clear(); set(2026, Calendar.DECEMBER, 4, 15, 30, 0)
    }.timeInMillis

    private fun midnight(y: Int, m: Int, d: Int) =
        Calendar.getInstance(utc).apply { clear(); set(y, m, d, 0, 0, 0) }.timeInMillis

    @Test fun today() {
        val r = rangeFor(Period.TODAY, now, utc)
        assertEquals(midnight(2026, Calendar.DECEMBER, 4), r.fromMillis)
        assertEquals(r.fromMillis + day, r.toMillis)
    }

    @Test fun lastSevenDaysIncludesToday() {
        val r = rangeFor(Period.LAST_7_DAYS, now, utc)
        assertEquals(midnight(2026, Calendar.NOVEMBER, 28), r.fromMillis)
        assertEquals(7 * day, r.toMillis - r.fromMillis)
    }

    @Test fun thisMonthStartsOnFirst() {
        val r = rangeFor(Period.THIS_MONTH, now, utc)
        assertEquals(midnight(2026, Calendar.DECEMBER, 1), r.fromMillis)
    }
}
