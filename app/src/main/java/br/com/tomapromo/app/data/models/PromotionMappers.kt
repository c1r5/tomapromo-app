package br.com.tomapromo.app.data.models

import java.time.Instant
import java.time.format.DateTimeParseException

private const val FALLBACK_MARKETPLACE = "Não identificado"
private const val FALLBACK_CATEGORY = "outros"
private const val DEFAULT_CURRENCY = "BRL"

fun PromotionDto.toDomain(): Offer = Offer(
    id = id,
    title = title.orEmpty(),
    marketplace = marketplace?.takeIf { it.isNotBlank() } ?: FALLBACK_MARKETPLACE,
    category = category?.takeIf { it.isNotBlank() } ?: FALLBACK_CATEGORY,
    priceInCents = price?.takeIf { it > 0 },
    currency = currency?.takeIf { it.isNotBlank() } ?: DEFAULT_CURRENCY,
    link = link.orEmpty(),
    imageUrl = image?.url?.takeIf { it.isNotBlank() },
    postedAt = postedAt?.toInstantOrNull(),
    coupons = coupons.map { it.trim() }.filter { it.isNotEmpty() }
)

fun PromotionsResponseDto.toDomain(): OffersPage = OffersPage(
    offers = promotions.map(PromotionDto::toDomain),
    page = page,
    perPage = perPage,
    total = total,
    totalPages = totalPages,
    facets = facets?.toDomain()
)

private fun FacetsDto.toDomain(): OffersFacets = OffersFacets(
    categories = categories.map(FacetCountDto::toDomain),
    marketplaces = marketplaces.map(FacetCountDto::toDomain),
    priceRange = priceRange?.let { PriceBounds(minInCents = it.min, maxInCents = it.max) }
)

private fun FacetCountDto.toDomain(): FacetCount = FacetCount(value = value, count = count)

/**
 * Parses the API timestamp (`2026-12-14T14:46:27Z`). Returns null on malformed input so a single
 * bad record cannot fail the whole page.
 */
private fun String.toInstantOrNull(): Instant? = try {
    Instant.parse(this)
} catch (parseError: DateTimeParseException) {
    null
}
