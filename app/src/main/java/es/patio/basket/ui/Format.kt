package es.patio.basket.ui

import java.text.NumberFormat
import java.util.Locale

fun Long.toEuros(): String {
    val format = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-ES"))
    return format.format(this) + " €"
}

fun Int.toOrdinalEs(): String = "$this.º"
