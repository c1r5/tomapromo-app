package br.com.tomapromo.app.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Envelope returned by `GET /v1/promotions`.
 *
 * Note the API sends both snake_case (`per_page`, `total_pages`) and camelCase (`priceRanges`)
 * keys, so every field is mapped explicitly.
 */
@Serializable
data class PromotionsResponseDto(
    @SerialName("promotions") val promotions: List<PromotionDto> = emptyList(),
    @SerialName("page") val page: Int = 1,
    @SerialName("per_page") val perPage: Int = 0,
    @SerialName("total") val total: Int = 0,
    @SerialName("total_pages") val totalPages: Int = 0,
    @SerialName("facets") val facets: FacetsDto? = null,
    @SerialName("priceRanges") val priceRanges: List<PriceRangeDto> = emptyList()
)

@Serializable
data class PromotionDto(
    @SerialName("id") val id: String,
    @SerialName("title") val title: String? = null,
    @SerialName("marketplace") val marketplace: String? = null,
    /** Price in cents (BRL). Absent for some promotions. */
    @SerialName("price") val price: Long? = null,
    @SerialName("currency") val currency: String? = null,
    @SerialName("link") val link: String? = null,
    @SerialName("category") val category: String? = null,
    @SerialName("posted_at") val postedAt: String? = null,
    @SerialName("coupons") val coupons: List<String> = emptyList(),
    @SerialName("image") val image: PromotionImageDto? = null
)

@Serializable
data class PromotionImageDto(
    @SerialName("url") val url: String? = null,
    @SerialName("width") val width: Int? = null,
    @SerialName("height") val height: Int? = null
)

@Serializable
data class FacetsDto(
    @SerialName("categories") val categories: List<FacetCountDto> = emptyList(),
    @SerialName("marketplaces") val marketplaces: List<FacetCountDto> = emptyList(),
    @SerialName("price_range") val priceRange: PriceBoundsDto? = null
)

@Serializable
data class FacetCountDto(
    @SerialName("value") val value: String,
    @SerialName("count") val count: Int = 0
)

@Serializable
data class PriceBoundsDto(
    @SerialName("min") val min: Long? = null,
    @SerialName("max") val max: Long? = null
)

@Serializable
data class PriceRangeDto(
    @SerialName("label") val label: String,
    @SerialName("min") val min: Long? = null,
    @SerialName("max") val max: Long? = null
)
