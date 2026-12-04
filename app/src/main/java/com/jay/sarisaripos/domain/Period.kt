package com.jay.sarisaripos.domain

import java.util.Calendar
import java.util.TimeZone

enum class Period(val label: String) {
    TODAY("Today"),
    LAST_7_DAYS("7 days"),
    THIS_MONTH("This month"),
}

/** Half-open range: from (inclusive) to (exclusive), in epoch millis. */
data class TimeRange(val fromMillis: Long, val toMillis: Long)

fun rangeFor(
    period: Period,
    nowMillis: Long = System.currentTimeMillis(),
    tz: TimeZone = TimeZone.getDefault(),
): TimeRange {
    val midnight = Calendar.getInstance(tz).apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val to = (midnight.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
    val from = (midnight.clone() as Calendar).apply {
        when (period) {
            Period.TODAY -> Unit
            Period.LAST_7_DAYS -> add(Calendar.DAY_OF_YEAR, -6)
            Period.THIS_MONTH -> set(Calendar.DAY_OF_MONTH, 1)
        }
    }.timeInMillis
    return TimeRange(from, to)
}
