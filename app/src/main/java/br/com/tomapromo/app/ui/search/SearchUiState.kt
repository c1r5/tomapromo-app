package br.com.tomapromo.app.ui.search

import br.com.tomapromo.app.ui.home.models.ProductModel

data class SearchUiState(
    val query: String = "",
    val results: List<ProductModel> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val error: String? = null,
)
