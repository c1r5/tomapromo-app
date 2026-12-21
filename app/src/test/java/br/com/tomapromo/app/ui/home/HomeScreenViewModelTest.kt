package br.com.tomapromo.app.ui.home

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.data.models.OffersPage
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.data.sources.DataException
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
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Instant

private fun offer(id: String) = Offer(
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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeScreenViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadNextPage_appendsOffersToTheInitialPage() = runTest {
        val requestedPages = mutableListOf<Int>()
        val viewModel = HomeScreenViewModel(FakeOffersRepository(requestedPages), SavedStateHandle(), SearchSelectionStore())
        runCurrent()

        viewModel.loadNextPage()
        runCurrent()

        assertEquals(listOf(1, 2), requestedPages)
        val content = viewModel.uiState.value as HomeUiState.Content
        assertEquals(listOf("offer-1", "offer-2"), content.products.map { it.title })
    }

    @Test
    fun loadNextPage_deduplicatesOffersAndIgnoresConcurrentRequests() = runTest {
        val repository = ControlledOffersRepository()
        val viewModel = HomeScreenViewModel(repository, SavedStateHandle(), SearchSelectionStore())
        runCurrent()

        viewModel.loadNextPage()
        viewModel.loadNextPage()
        runCurrent()

        val loadingContent = viewModel.uiState.value as HomeUiState.Content
        assertEquals(listOf("shared"), loadingContent.products.map { it.title })
        assertEquals(true, loadingContent.isLoadingNextPage)

        repository.pageTwo[0].complete(Result.failure(DataException.Network(IllegalStateException("network error"))))
        runCurrent()

        val contentAfterFailure = viewModel.uiState.value as HomeUiState.Content
        assertEquals(listOf("shared"), contentAfterFailure.products.map { it.title })
        assertEquals(false, contentAfterFailure.isLoadingNextPage)
        assertEquals("Sem conexão. Verifique sua internet e tente novamente.", contentAfterFailure.nextPageError)

        viewModel.loadNextPage()
        runCurrent()
        repository.pageTwo[1].complete(Result.success(repository.page(2, listOf(offer("second")))))
        runCurrent()

        assertEquals(listOf(1, 2, 2), repository.requestedPages)
        val contentAfterRetry = viewModel.uiState.value as HomeUiState.Content
        assertEquals(listOf("shared", "second"), contentAfterRetry.products.map { it.title })
        assertEquals(null, contentAfterRetry.nextPageError)
    }

    @Test
    fun loadNextPage_doesNotRequestBeyondLastPage() = runTest {
        val requestedPages = mutableListOf<Int>()
        val viewModel = HomeScreenViewModel(LastPageOffersRepository(requestedPages), SavedStateHandle(), SearchSelectionStore())
        runCurrent()

        viewModel.loadNextPage()
        runCurrent()
        viewModel.loadNextPage()
        runCurrent()

        assertEquals(listOf(1, 2), requestedPages)
        val content = viewModel.uiState.value as HomeUiState.Content
        assertEquals(listOf("offer-1", "offer-2"), content.products.map { it.title })
        assertEquals(false, content.isLoadingNextPage)
    }

    @Test
    fun restoreCurrentPage_reloadsOffersUntilSavedIndexIsAvailable() = runTest {
        val requestedPages = mutableListOf<Int>()
        val repository = PagedOffersRepository(requestedPages)
        val savedStateHandle = SavedStateHandle()
        val firstViewModel = HomeScreenViewModel(repository, savedStateHandle, SearchSelectionStore())
        runCurrent()
        firstViewModel.setCurrentPagerPage(25)

        val restoredViewModel = HomeScreenViewModel(
            repository,
            SavedStateHandle(mapOf("currentPagerPage" to savedStateHandle.get<Int>("currentPagerPage"))),
            SearchSelectionStore()
        )
        runCurrent()

        assertEquals(listOf(1, 1, 2), requestedPages)
        val content = restoredViewModel.uiState.value as HomeUiState.Content
        assertEquals(40, content.products.size)
        assertEquals(25, restoredViewModel.currentPagerPage.value)

        val shortCatalogState = SavedStateHandle(mapOf("currentPagerPage" to 80))
        val shortCatalogViewModel = HomeScreenViewModel(ShortCatalogRepository(), shortCatalogState, SearchSelectionStore())
        runCurrent()
        val shortCatalogContent = shortCatalogViewModel.uiState.value as HomeUiState.Content
        assertEquals(9, shortCatalogViewModel.currentPagerPage.value)
        assertEquals(10, shortCatalogContent.products.size)
    }

    private class ShortCatalogRepository : OffersRepository {
        override suspend fun getOffers(
            page: Int,
            perPage: Int,
            query: String,
            category: String,
            marketplace: String,
        ): Result<OffersPage> = Result.success(
            OffersPage(
                offers = (0 until 10).map { index -> offer("short-$index") },
                page = 1,
                perPage = 20,
                total = 10,
                totalPages = 1,
                facets = null
            )
        )
    }

    private class PagedOffersRepository(private val requestedPages: MutableList<Int>) : OffersRepository {
        override suspend fun getOffers(
            page: Int,
            perPage: Int,
            query: String,
            category: String,
            marketplace: String,
        ): Result<OffersPage> {
            requestedPages += page
            val offers = (0 until perPage).map { index -> offer("offer-${(page - 1) * perPage + index}") }
            return Result.success(
                OffersPage(
                    offers = offers,
                    page = page,
                    perPage = perPage,
                    total = 40,
                    totalPages = 2,
                    facets = null
                )
            )
        }

    }

    private class LastPageOffersRepository(private val requestedPages: MutableList<Int>) : OffersRepository {
        override suspend fun getOffers(
            page: Int,
            perPage: Int,
            query: String,
            category: String,
            marketplace: String,
        ): Result<OffersPage> {
            requestedPages += page
            return Result.success(
                OffersPage(
                    offers = listOf(offer("offer-$page")),
                    page = page,
                    perPage = perPage,
                    total = 2,
                    totalPages = 2,
                    facets = null
                )
            )
        }

    }

    private inner class ControlledOffersRepository : OffersRepository {
        val requestedPages = mutableListOf<Int>()
        val pageTwo = mutableListOf<CompletableDeferred<Result<OffersPage>>>()

        override suspend fun getOffers(
            page: Int,
            perPage: Int,
            query: String,
            category: String,
            marketplace: String,
        ): Result<OffersPage> {
            requestedPages += page
            return when (page) {
                1 -> Result.success(page(page, listOf(offer("shared"), offer("shared"))))
                2 -> CompletableDeferred<Result<OffersPage>>().also { pageTwo += it }.await()
                else -> error("Unexpected page $page")
            }
        }

        fun page(page: Int, offers: List<Offer>) = OffersPage(
            offers = offers,
            page = page,
            perPage = 20,
            total = 40,
            totalPages = 2,
            facets = null
        )
    }

    private class FakeOffersRepository(private val requestedPages: MutableList<Int>) : OffersRepository {
        override suspend fun getOffers(
            page: Int,
            perPage: Int,
            query: String,
            category: String,
            marketplace: String,
        ): Result<OffersPage> {
            requestedPages += page
            return Result.success(
                OffersPage(
                    offers = listOf(offer("offer-$page")),
                    page = page,
                    perPage = perPage,
                    total = 2,
                    totalPages = 2,
                    facets = null
                )
            )
        }

        private fun offer(id: String) = Offer(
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
