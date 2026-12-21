package br.com.tomapromo.app.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.data.sources.DataException
import br.com.tomapromo.app.data.sources.OffersApi
import br.com.tomapromo.app.ui.home.models.ProductModel
import br.com.tomapromo.app.ui.search.SearchSelectionStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeScreenViewModel(
    private val offersRepository: OffersRepository,
    private val savedStateHandle: SavedStateHandle,
    private val searchSelectionStore: SearchSelectionStore
) : ViewModel() {

    companion object {
        private const val CURRENT_PAGER_PAGE = "currentPagerPage"
    }

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var nextPageJob: Job? = null
    private var currentPage = 0
    private var hasNextPage = true
    private val loadedOfferIds = mutableSetOf<String>()
    private var feedProducts: List<ProductModel> = emptyList()
    private var searchProducts: List<ProductModel> = emptyList()
    private var selectionVersion = 0
    private val savedPagerPage = savedStateHandle.getStateFlow(CURRENT_PAGER_PAGE, 0)
    val currentPagerPage = savedPagerPage

    init {
        viewModelScope.launch {
            searchSelectionStore.selection.collect { selection ->
                if (selection != null) {
                    searchProducts = (listOf(selection.selectedOffer) + selection.searchResults)
                        .toProductModels()
                    selectionVersion++
                    publishContent()
                }
            }
        }
        loadOffers()
    }

    fun setCurrentPagerPage(page: Int) {
        savedStateHandle[CURRENT_PAGER_PAGE] = page.coerceAtLeast(0)
    }

    fun loadOffers() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            currentPage = 0
            hasNextPage = true
            loadedOfferIds.clear()
            feedProducts = emptyList()
            nextPageJob?.cancel()
            _uiState.value = HomeUiState.Loading

            var requestedPage = OffersApi.FIRST_PAGE
            val targetIndex = savedPagerPage.value
            do {
                offersRepository.getOffers(page = requestedPage)
                    .onSuccess { page ->
                        currentPage = page.page
                        hasNextPage = page.hasNextPage
                        val uniqueOffers = page.offers.filter { loadedOfferIds.add(it.id) }
                        feedProducts = feedProducts + uniqueOffers.toProductModels()
                        requestedPage = page.page + 1
                    }
                    .onFailure { throwable ->
                        _uiState.value = if (feedProducts.isEmpty() && searchProducts.isEmpty()) {
                            HomeUiState.Error(throwable.toUserMessage())
                        } else {
                            HomeUiState.Content(
                                products = feedProducts,
                                searchProducts = searchProducts,
                                selectionVersion = selectionVersion,
                                nextPageError = if (feedProducts.isEmpty()) throwable.toUserMessage() else null
                            )
                        }
                        return@launch
                    }
            } while (hasNextPage && (searchProducts + feedProducts).lastIndex < targetIndex)

            val availableProducts = (searchProducts + feedProducts).distinctBy(ProductModel::productURL)
            val restoredIndex = targetIndex.coerceAtMost(availableProducts.lastIndex.coerceAtLeast(0))
            if (restoredIndex != targetIndex) setCurrentPagerPage(restoredIndex)
            publishContent()
        }
    }

    fun loadNextPage() {
        val content = _uiState.value as? HomeUiState.Content ?: return
        if (!hasNextPage || nextPageJob?.isActive == true) return

        _uiState.value = content.copy(isLoadingNextPage = true, nextPageError = null)
        nextPageJob = viewModelScope.launch {
            val nextPage = currentPage + 1
            offersRepository.getOffers(page = nextPage)
                .onSuccess { page ->
                    currentPage = page.page
                    hasNextPage = page.hasNextPage
                    val newOffers = page.offers.filter { loadedOfferIds.add(it.id) }
                    feedProducts = feedProducts + newOffers.toProductModels()
                    _uiState.value = HomeUiState.Content(
                        products = feedProducts,
                        searchProducts = searchProducts,
                        selectionVersion = selectionVersion
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = content.copy(
                        isLoadingNextPage = false,
                        nextPageError = throwable.toUserMessage()
                    )
                }
        }
    }

    private fun publishContent() {
        val currentState = _uiState.value as? HomeUiState.Content
        _uiState.value = HomeUiState.Content(
            products = feedProducts,
            searchProducts = searchProducts,
            selectionVersion = selectionVersion,
            isLoadingNextPage = currentState?.isLoadingNextPage ?: false,
            nextPageError = currentState?.nextPageError
        )
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is DataException.Network -> "Sem conexão. Verifique sua internet e tente novamente."
        is DataException.Http -> "Não foi possível carregar as promoções (erro $code)."
        else -> "Algo deu errado ao carregar as promoções."
    }
}
