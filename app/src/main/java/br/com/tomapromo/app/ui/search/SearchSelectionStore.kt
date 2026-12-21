package br.com.tomapromo.app.ui.search

import br.com.tomapromo.app.data.models.Offer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SearchSelection(
    val selectedOffer: Offer,
    val searchResults: List<Offer>
)

class SearchSelectionStore {
    private val _searchState = MutableStateFlow(SearchUiState())
    val searchState = _searchState.asStateFlow()

    private val _selection = MutableStateFlow<SearchSelection?>(null)
    val selection = _selection.asStateFlow()

    private var offers: List<Offer> = emptyList()

    fun updateSearch(state: SearchUiState, offers: List<Offer> = this.offers) {
        _searchState.value = state
        this.offers = offers
    }

    fun offerFor(productURL: String): Offer? = offers.firstOrNull { it.link == productURL }

    fun selectOffer(offer: Offer) {
        _selection.value = SearchSelection(offer, offers)
    }
}
