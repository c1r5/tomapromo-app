package br.com.tomapromo.app.data.repositories

import br.com.tomapromo.app.data.models.OffersPage
import br.com.tomapromo.app.data.sources.OffersDataSource

/**
 * Default [OffersRepository] backed by the remote [OffersDataSource].
 */
class OffersRepositoryImpl(
    private val dataSource: OffersDataSource,
) : OffersRepository {

    override suspend fun getOffers(
        page: Int,
        perPage: Int,
        query: String,
        category: String,
        marketplace: String,
    ): Result<OffersPage> = dataSource.fetchOffers(
        page = page,
        perPage = perPage,
        query = query,
        category = category,
        marketplace = marketplace,
    )
}
