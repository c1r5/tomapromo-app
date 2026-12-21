package br.com.tomapromo.app.ui.home

import br.com.tomapromo.app.ui.home.models.ProductModel
import org.junit.Assert.assertEquals
import org.junit.Test

class PrioritizedProductsTest {

    @Test
    fun selectionMovesChosenOfferToFeedStartAndRemovesDuplicates() {
        val selected = product("selected", "Oferta selecionada")
        val anotherSearchResult = product("search", "Outro resultado")
        val normalOffer = product("normal", "Oferta do feed")
        val duplicateSelected = product("selected", "Versão repetida")
        val prioritizedProducts = PrioritizedProducts()

        prioritizedProducts.updateFeed(listOf(normalOffer, duplicateSelected))
        prioritizedProducts.prioritize(listOf(selected, anotherSearchResult, duplicateSelected))

        assertEquals(
            listOf(selected, anotherSearchResult, normalOffer),
            prioritizedProducts.products
        )
    }

    private fun product(url: String, title: String) = ProductModel(
        imageURL = "https://example.com/$url.jpg",
        marketplace = "Loja",
        title = title,
        category = "Eletrônicos",
        priceText = "R$ 10,00",
        postedAt = "Agora",
        productURL = "https://example.com/$url",
        coupons = emptyList()
    )
}
