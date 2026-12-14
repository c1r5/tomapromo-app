package br.com.tomapromo.app.ui.common

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private val ptBR: Locale = Locale.forLanguageTag("pt-BR")
private const val DEFAULT_CURRENCY = "BRL"

/**
 * Formats a price expressed in cents (`5870` -> `R$ 58,70`).
 *
 * Returns null when the source published no price, so the UI can hide the field
 * instead of rendering `R$ 0,00`.
 */
fun formatPriceInCents(priceInCents: Long?, currency: String = DEFAULT_CURRENCY): String? {
    if (priceInCents == null || priceInCents <= 0) return null

    val amount = BigDecimal(priceInCents).movePointLeft(2)
    val number = NumberFormat.getNumberInstance(ptBR).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }.format(amount)

    return if (currency.equals(DEFAULT_CURRENCY, ignoreCase = true)) {
        "R$ $number"
    } else {
        // Surface non-BRL codes verbatim rather than mislabeling the amount.
        "$currency $number"
    }
}
