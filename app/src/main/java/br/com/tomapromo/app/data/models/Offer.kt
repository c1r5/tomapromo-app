package br.com.tomapromo.app.data.models

import java.time.Instant

/**
 * Domain representation of a promotion, ready to be consumed by the UI layer.
 */
data class Offer(
    val id: String,
    val title: String,
    val marketplace: String,
    val category: String,
    /** Price in cents (BRL), or null when the source published no price. */
    val priceInCents: Long?,
    val currency: String,
    /** Deep link that resolves through the API's `/go/{id}` redirect. */
    val link: String,
    val imageUrl: String?,
    val postedAt: Instant?,
    /** Coupon codes attached to the promotion; empty when the source published none. */
    val coupons: List<String> = emptyList()
)

/**
 * One page of promotions plus the metadata needed for paging and filters.
 */
data class OffersPage(
    val offers: List<Offer>,
    val page: Int,
    val perPage: Int,
    val total: Int,
    val totalPages: Int,
    val facets: OffersFacets?
) {
    val hasNextPage: Boolean get() = page < totalPages
}

data class OffersFacets(
    val categories: List<FacetCount>,
    val marketplaces: List<FacetCount>,
    val priceRange: PriceBounds?
)

data class FacetCount(
    val value: String,
    val count: Int
)

data class PriceBounds(
    val minInCents: Long?,
    val maxInCents: Long?
)
