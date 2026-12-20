package br.com.tomapromo.app.ui.home

import br.com.tomapromo.app.ui.home.models.ProductModel

sealed interface HomeUiState {

    data object Loading : HomeUiState

    data class Content(
        val products: List<ProductModel>,
        val isLoadingNextPage: Boolean = false,
        val nextPageError: String? = null
    ) : HomeUiState

    data class Error(val message: String) : HomeUiState
}
