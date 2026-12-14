package br.com.tomapromo.app.ui.home

import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.ui.common.formatPriceInCents
import br.com.tomapromo.app.ui.common.formatRelativeTime
import br.com.tomapromo.app.ui.home.models.ProductModel
import java.time.Instant

/**
 * Bridges the data layer [Offer] to the UI layer [ProductModel], which expects
 * pre-formatted display strings.
 */
fun Offer.toProductModel(now: Instant = Instant.now()): ProductModel = ProductModel(
    imageURL = imageUrl.orEmpty(),
    marketplace = marketplace,
    title = title,
    category = category,
    priceText = formatPriceInCents(priceInCents, currency) ?: "Preço indisponível",
    postedAt = formatRelativeTime(postedAt, now),
    productURL = link,
    coupons = emptyList()
)

fun List<Offer>.toProductModels(now: Instant = Instant.now()): List<ProductModel> =
    map { it.toProductModel(now) }
