package br.com.tomapromo.app.ui.home

import br.com.tomapromo.app.ui.home.models.ProductModel

internal class PrioritizedProducts {
    private var feedProducts: List<ProductModel> = emptyList()
    private var selectedProducts: List<ProductModel> = emptyList()

    val products: List<ProductModel>
        get() = (selectedProducts + feedProducts).distinctBy(ProductModel::productURL)

    fun updateFeed(products: List<ProductModel>) {
        feedProducts = products
    }

    fun prioritize(products: List<ProductModel>) {
        selectedProducts = products
    }
}
