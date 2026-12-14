package br.com.tomapromo.app.data.repositories

import br.com.tomapromo.app.data.models.OffersPage
import br.com.tomapromo.app.data.sources.OffersApi

/**
 * Contract the presentation layer depends on. Keeps the data source implementation
 * swap-friendly (remote today, cache or database tomorrow).
 */
interface OffersRepository {

    suspend fun getOffers(
        page: Int = OffersApi.FIRST_PAGE,
        perPage: Int = OffersApi.DEFAULT_PAGE_SIZE,
        query: String = "",
        category: String = "",
        marketplace: String = "",
    ): Result<OffersPage>
}
