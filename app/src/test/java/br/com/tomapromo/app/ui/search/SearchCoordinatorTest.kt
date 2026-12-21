package br.com.tomapromo.app.ui.search

import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.data.models.OffersPage
import br.com.tomapromo.app.data.repositories.OffersRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.Instant
import java.util.Collections

class SearchCoordinatorTest {

    @Test
    fun debouncesLatestQueryCancelsPreviousRequestAndPublishesResults() = runBlocking {
        val requestedQueries = Collections.synchronizedList(mutableListOf<String>())
        val staleRequestCancelled = CompletableDeferred<Unit>()
        val resultOffer = Offer(
            id = "offer-1",
            title = "Fone Bluetooth com cancelamento de ruído",
            marketplace = "Amazon",
            category = "Áudio",
            priceInCents = 34990,
            currency = "BRL",
            link = "https://example.com/offer-1",
            imageUrl = "https://example.com/image.jpg",
            postedAt = Instant.parse("2026-12-20T12:00:00Z")
        )
        val repository = object : OffersRepository {
            override suspend fun getOffers(
                page: Int,
                perPage: Int,
                query: String,
                category: String,
                marketplace: String
            ): Result<OffersPage> {
                requestedQueries += query
                if (query == "fone") {
                    try {
                        awaitCancellation()
                    } finally {
                        staleRequestCancelled.complete(Unit)
                    }
                }
                return Result.success(
                    OffersPage(
                        offers = listOf(resultOffer),
                        page = 1,
                        perPage = 20,
                        total = 1,
                        totalPages = 1,
                        facets = null
                    )
                )
            }
        }
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val coordinator = SearchCoordinator(
            repository,
            scope,
            SearchSelectionStore(),
            debounceMillis = 250
        )

        try {
            coordinator.updateQuery("  fone  ")
            withTimeout(1_000) {
                while (requestedQueries.isEmpty()) delay(5)
            }

            coordinator.updateQuery("fone bluetooth")
            delay(100)
            assertEquals(listOf("fone"), requestedQueries.toList())
            withTimeout(1_000) { staleRequestCancelled.await() }

            val content = withTimeout(2_000) {
                coordinator.uiState.first { it.results.isNotEmpty() && !it.isLoading }
            }

            assertEquals(listOf("fone", "fone bluetooth"), requestedQueries.toList())
            assertEquals("fone bluetooth", content.query)
            assertFalse(content.isLoading)
            assertEquals("Fone Bluetooth com cancelamento de ruído", content.results.single().title)
            assertEquals("R$ 349,90", content.results.single().priceText)
        } finally {
            scope.cancel()
        }
    }
}
