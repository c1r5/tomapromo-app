package br.com.tomapromo.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.tomapromo.app.data.models.Offer
import br.com.tomapromo.app.data.repositories.OffersRepository

class SearchScreenViewModel(
    offersRepository: OffersRepository,
    private val selectionStore: SearchSelectionStore
) : ViewModel() {
    private val coordinator = SearchCoordinator(offersRepository, viewModelScope, selectionStore)
    val uiState = coordinator.uiState
    fun updateQuery(query: String) = coordinator.updateQuery(query)

    fun retry() = coordinator.retry()

    fun offerFor(productURL: String): Offer? = coordinator.offerFor(productURL)

    fun selectOffer(offer: Offer) = selectionStore.selectOffer(offer)
}
