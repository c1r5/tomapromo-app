package br.com.tomapromo.app.ui.home.models

data class ProductModel(
    val imageURL: String,
    val marketplace: String,
    val title: String,
    val category: String,
    val priceText: String,
    val postedAt: String,
    val productURL: String,
    val coupons: List<String>
)