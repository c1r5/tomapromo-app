package br.com.tomapromo.app.ui.home

import androidx.lifecycle.SavedStateHandle
import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.data.models.OffersPage
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.ui.search.SearchSelectionStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class SearchPrioritizedPaginationTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun selectingSearchResultKeepsPaginationStateAndDeduplicatesFeed() = runTest {
        val repository = DeferredPageRepository()
        val selectionStore = SearchSelectionStore()
        val home = HomeScreenViewModel(repository, SavedStateHandle(), selectionStore)
        runCurrent()

        home.loadNextPage()
        runCurrent()
        selectionStore.updateSearch(
            state = br.com.tomapromo.app.ui.search.SearchUiState(query = "fone", hasSearched = true),
            offers = listOf(offer("search-2"), offer("feed-1"))
        )
        selectionStore.selectOffer(offer("search-2"))
        runCurrent()

        val loadingState = home.uiState.value as HomeUiState.Content
        assertTrue(loadingState.isLoadingNextPage)
        assertEquals(
            listOf("search-2", "feed-1"),
            (loadingState.searchProducts + loadingState.products)
                .distinctBy { it.productURL }
                .map { it.title }
        )

        repository.nextPage.complete(
            Result.success(repository.page(2, listOf(offer("feed-1"), offer("feed-2"))))
        )
        runCurrent()

        val completedState = home.uiState.value as HomeUiState.Content
        assertEquals(
            listOf("search-2", "feed-1", "feed-2"),
            (completedState.searchProducts + completedState.products)
                .distinctBy { it.productURL }
                .map { it.title }
        )
        assertEquals(false, completedState.isLoadingNextPage)
    }

    private class DeferredPageRepository : OffersRepository {
        val nextPage = CompletableDeferred<Result<OffersPage>>()

        override suspend fun getOffers(
            page: Int,
            perPage: Int,
            query: String,
            category: String,
            marketplace: String
        ): Result<OffersPage> = when (page) {
            1 -> Result.success(page(1, listOf(offer("feed-1"))))
            2 -> nextPage.await()
            else -> error("Unexpected page $page")
        }

        fun page(page: Int, offers: List<Offer>) = OffersPage(
            offers = offers,
            page = page,
            perPage = 1,
            total = 2,
            totalPages = 2,
            facets = null
        )
    }

    private companion object {
        fun offer(id: String) = Offer(
            id = id,
            title = id,
            marketplace = "Loja",
            category = "Categoria",
            priceInCents = 1000,
            currency = "BRL",
            link = "https://example.com/$id",
            imageUrl = null,
            postedAt = Instant.EPOCH
        )
    }
}
