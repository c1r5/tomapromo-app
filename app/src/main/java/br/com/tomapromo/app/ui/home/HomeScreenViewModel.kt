package br.com.tomapromo.app.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.data.sources.DataException
import br.com.tomapromo.app.data.sources.OffersApi
import br.com.tomapromo.app.ui.home.models.ProductModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeScreenViewModel(
    private val offersRepository: OffersRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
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
    private val savedPagerPage = savedStateHandle.getStateFlow(CURRENT_PAGER_PAGE, 0)
    val currentPagerPage = savedPagerPage

    init {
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
            nextPageJob?.cancel()
            _uiState.value = HomeUiState.Loading

            var requestedPage = OffersApi.FIRST_PAGE
            var products = emptyList<ProductModel>()
            val targetIndex = savedPagerPage.value
            do {
                offersRepository.getOffers(page = requestedPage)
                    .onSuccess { page ->
                        currentPage = page.page
                        hasNextPage = page.hasNextPage
                        val uniqueOffers = page.offers.filter { loadedOfferIds.add(it.id) }
                        products = products + uniqueOffers.toProductModels()
                        requestedPage = page.page + 1
                    }
                    .onFailure { throwable ->
                        _uiState.value = if (products.isEmpty()) {
                            HomeUiState.Error(throwable.toUserMessage())
                        } else {
                            HomeUiState.Content(products = products)
                        }
                        return@launch
                    }
            } while (hasNextPage && products.lastIndex < targetIndex)

            val restoredIndex = targetIndex.coerceAtMost(products.lastIndex.coerceAtLeast(0))
            if (restoredIndex != targetIndex) setCurrentPagerPage(restoredIndex)
            _uiState.value = HomeUiState.Content(products)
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
                    _uiState.value = HomeUiState.Content(
                        products = content.products + newOffers.toProductModels(),
                        isLoadingNextPage = false,
                        nextPageError = null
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

    private fun Throwable.toUserMessage(): String = when (this) {
        is DataException.Network -> "Sem conexão. Verifique sua internet e tente novamente."
        is DataException.Http -> "Não foi possível carregar as promoções (erro $code)."
        else -> "Algo deu errado ao carregar as promoções."
    }
}
