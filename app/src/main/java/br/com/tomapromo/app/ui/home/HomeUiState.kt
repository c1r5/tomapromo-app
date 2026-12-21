package br.com.tomapromo.app.ui.home

import br.com.tomapromo.app.ui.home.models.ProductModel

sealed interface HomeUiState {

    data object Loading : HomeUiState

    data class Content(val products: List<ProductModel>, val selectionVersion: Int = 0) : HomeUiState

    data class Error(val message: String) : HomeUiState
}
