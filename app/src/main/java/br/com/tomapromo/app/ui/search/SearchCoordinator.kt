package br.com.tomapromo.app.ui.search

import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.data.sources.DataException
import br.com.tomapromo.app.ui.home.toProductModels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class SearchCoordinator(
    private val offersRepository: OffersRepository,
    private val scope: CoroutineScope,
    private val selectionStore: SearchSelectionStore,
    private val debounceMillis: Long = DEFAULT_DEBOUNCE_MILLIS,
) {
    private val _uiState = MutableStateFlow(selectionStore.searchState.value)
    val uiState = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun updateQuery(query: String) {
        val normalizedQuery = query.trim()
        searchJob?.cancel()

        if (normalizedQuery.isEmpty()) {
            _uiState.value = SearchUiState()
            selectionStore.updateSearch(_uiState.value, emptyList())
            return
        }

        _uiState.value = SearchUiState(query = query)
        selectionStore.updateSearch(_uiState.value)
        searchJob = scope.launch {
            delay(debounceMillis)
            _uiState.value = SearchUiState(query = query, isLoading = true)
            selectionStore.updateSearch(_uiState.value)
            offersRepository.getOffers(query = normalizedQuery)
                .onSuccess { page ->
                    val offers = page.offers
                    _uiState.value = SearchUiState(
                        query = query,
                        results = offers.toProductModels(),
                        hasSearched = true
                    )
                    selectionStore.updateSearch(_uiState.value, offers)
                }
                .onFailure { throwable ->
                    _uiState.value = SearchUiState(
                        query = query,
                        error = throwable.toSearchError(),
                        hasSearched = true
                    )
                    selectionStore.updateSearch(_uiState.value)
                }
        }
    }

    fun offerFor(productURL: String): Offer? = selectionStore.offerFor(productURL)

    fun retry() {
        val query = _uiState.value.query
        if (query.isNotBlank()) updateQuery(query)
    }

    private fun Throwable.toSearchError(): String = when (this) {
        is DataException.Network -> "Sem conexão. Verifique sua internet e tente novamente."
        is DataException.Http -> "Não foi possível buscar promoções (erro $code)."
        else -> "Algo deu errado ao buscar promoções."
    }

    private companion object {
        const val DEFAULT_DEBOUNCE_MILLIS = 300L
    }
}
