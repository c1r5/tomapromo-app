package br.com.tomapromo.app.ui.home

import androidx.lifecycle.ViewModel
import br.com.tomapromo.app.data.repositories.OffersRepository
import br.com.tomapromo.app.ui.home.models.ProductModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class HomeScreenViewModel(private val offersRepository: OffersRepository) : ViewModel() {
    private val _products = MutableStateFlow<List<ProductModel>>(emptyList())
    val products = _products.asStateFlow()
}