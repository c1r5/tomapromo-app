package br.com.tomapromo.app.ui.search

import br.com.tomapromo.app.data.models.Offer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant

class SearchSelectionStoreTest {

    @Test
    fun selectedOfferIsFirstInPriorityListAndSearchStateSurvivesNavigation() = runBlocking {
        val store = SearchSelectionStore()
        val firstResult = offer("first", "Primeiro resultado")
        val selectedResult = offer("selected", "Resultado selecionado")
        val searchState = SearchUiState(query = "fone", hasSearched = true)
        store.updateSearch(searchState, listOf(firstResult, selectedResult))

        assertEquals(searchState, store.searchState.value)
        store.selectOffer(selectedResult)

        assertEquals(
            SearchSelection(selectedResult, listOf(firstResult, selectedResult)),
            store.selection.first()
        )
        assertEquals(searchState, store.searchState.value)
        assertEquals(selectedResult, store.offerFor("https://example.com/selected"))
    }

    private fun offer(id: String, title: String) = Offer(
        id = id,
        title = title,
        marketplace = "Amazon",
        category = "Áudio",
        priceInCents = 34990,
        currency = "BRL",
        link = "https://example.com/$id",
        imageUrl = "https://example.com/$id.jpg",
        postedAt = Instant.parse("2026-12-20T12:00:00Z")
    )
}
