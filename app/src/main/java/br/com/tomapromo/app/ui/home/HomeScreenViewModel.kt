package br.com.tomapromo.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.data.sources.DataException
import br.com.tomapromo.app.ui.search.SearchSelectionStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeScreenViewModel(
    private val offersRepository: OffersRepository,
    private val searchSelectionStore: SearchSelectionStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private val prioritizedProducts = PrioritizedProducts()
    private var selectionVersion = 0

    init {
        viewModelScope.launch {
            searchSelectionStore.selection.collect { selection ->
                if (selection != null) {
                    prioritizedProducts.prioritize(
                        (listOf(selection.selectedOffer) + selection.searchResults).toProductModels()
                    )
                    val currentState = _uiState.value
                    if (currentState is HomeUiState.Content) {
                        selectionVersion++
                        _uiState.value = HomeUiState.Content(prioritizedProducts.products, selectionVersion)
                    }
                }
            }
        }
        loadOffers()
    }

    fun loadOffers() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            offersRepository.getOffers()
                .onSuccess { page ->
                    prioritizedProducts.updateFeed(page.offers.toProductModels())
                    _uiState.value = HomeUiState.Content(prioritizedProducts.products)
                }
                .onFailure { throwable ->
                    _uiState.value = HomeUiState.Error(throwable.toUserMessage())
                }
        }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is DataException.Network -> "Sem conexão. Verifique sua internet e tente novamente."
        is DataException.Http -> "Não foi possível carregar as promoções (erro $code)."
        else -> "Algo deu errado ao carregar as promoções."
    }
}
