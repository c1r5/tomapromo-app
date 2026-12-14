package br.com.tomapromo.app.data.sources

import br.com.tomapromo.app.data.models.PromotionsResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit contract for `https://api.tomapromo.com.br/v1/`.
 *
 * The backend exposes a single collection endpoint; there is no per-promotion detail route
 * (`GET /v1/promotions/{id}` returns 404), so the list payload carries everything the UI needs.
 */
interface OffersApi {

    @GET("promotions")
    suspend fun getPromotions(
        @Query("page") page: Int = FIRST_PAGE,
        @Query("per_page") perPage: Int = DEFAULT_PAGE_SIZE,
        @Query("include_facets") includeFacets: Boolean = true,
        @Query("sort_by") sortBy: String = SortBy.TIME,
        @Query("q") query: String = "",
        @Query("category") category: String = "",
        @Query("marketplace") marketplace: String = ""
    ): PromotionsResponseDto

    companion object {
        const val FIRST_PAGE = 1
        const val DEFAULT_PAGE_SIZE = 20

        object SortBy {
            const val TIME = "time"
        }
    }
}
