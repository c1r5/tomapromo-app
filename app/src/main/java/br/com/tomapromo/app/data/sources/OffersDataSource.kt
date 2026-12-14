package br.com.tomapromo.app.data.sources

import br.com.tomapromo.app.data.models.OffersPage
import br.com.tomapromo.app.data.models.toDomain
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

/**
 * Remote source for promotions. Owns the network concerns (threading, error mapping)
 * so that upper layers only deal with domain types and [Result].
 */
class OffersDataSource(
    private val api: OffersApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {

    suspend fun fetchOffers(
        page: Int = OffersApi.FIRST_PAGE,
        perPage: Int = OffersApi.DEFAULT_PAGE_SIZE,
        query: String = "",
        category: String = "",
        marketplace: String = "",
        includeFacets: Boolean = true,
    ): Result<OffersPage> = safeApiCall {
        api.getPromotions(
            page = page,
            perPage = perPage,
            includeFacets = includeFacets,
            query = query,
            category = category,
            marketplace = marketplace,
        ).toDomain()
    }

    /**
     * Runs [block] on the IO dispatcher and converts any thrown exception into a [Result.failure]
     * so callers never have to deal with try/catch.
     */
    private suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
        withContext(ioDispatcher) {
            try {
                Result.success(block())
            } catch (cancellation: CancellationException) {
                // Never swallow cancellations: structured concurrency depends on them propagating.
                throw cancellation
            } catch (throwable: Throwable) {
                Result.failure(throwable.toDataException())
            }
        }

    private fun Throwable.toDataException(): Throwable = when (this) {
        is HttpException -> DataException.Http(
            code = code(),
            responseBody = response()?.errorBody()?.string(),
        )
        is IOException -> DataException.Network(this)
        else -> DataException.Unknown(this)
    }
}

/**
 * Errors surfaced by the data layer.
 */
sealed class DataException(message: String, cause: Throwable? = null) : Exception(message, cause) {

    class Http(val code: Int, val responseBody: String?) :
        DataException("HTTP $code${responseBody?.let { ": $it" }.orEmpty()}")

    class Network(cause: Throwable) : DataException("Network unavailable", cause)

    class Unknown(cause: Throwable) : DataException(cause.message ?: "Unexpected error", cause)
}
