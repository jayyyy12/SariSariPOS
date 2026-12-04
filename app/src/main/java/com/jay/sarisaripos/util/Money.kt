package com.jay.sarisaripos.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

/** All money is stored as Long centavos to avoid floating point errors. */
fun formatPeso(centavos: Long): String =
    "₱" + String.format(Locale.US, "%,.2f", centavos / 100.0)

/** "125.5" -> 12550. Returns null for blank, negative or invalid input. */
fun parsePesoToCentavos(text: String): Long? = try {
    val value = BigDecimal(text.trim().replace(",", ""))
    if (value.signum() < 0) null
    else value.multiply(BigDecimal(100)).setScale(0, RoundingMode.HALF_UP).toLong()
} catch (e: NumberFormatException) {
    null
}

/** cost + markup% -> suggested selling price, rounded to the nearest peso-centavo. */
fun priceWithMarkup(costCentavos: Long, markupPercent: Double): Long =
    BigDecimal(costCentavos)
        .multiply(BigDecimal.valueOf(1 + markupPercent / 100.0))
        .setScale(0, RoundingMode.HALF_UP)
        .toLong()
