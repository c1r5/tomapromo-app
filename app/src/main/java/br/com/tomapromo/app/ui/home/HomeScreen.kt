package br.com.tomapromo.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.tomapromo.app.ui.home.components.ProductCard
import br.com.tomapromo.app.ui.home.models.ProductModel
import br.com.tomapromo.app.ui.theme.TomapromoAppTheme
import br.com.tomapromo.app.ui.theme.TomapromoBlack
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(vm: HomeScreenViewModel = koinViewModel()) {
    val productList by vm.products.collectAsState()

    HomeScreenContent(productList)
}

@Composable
fun HomeScreenContent(productList: List<ProductModel>) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .background(TomapromoBlack),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(productList) { product ->
            ProductCard(product)
        }
    }
}

private val sampleProducts = listOf(
    ProductModel(
        imageURL = "https://picsum.photos/seed/tv/800/450",
        marketplace = "Mercado Livre",
        title = "Smart TV 55\" 4K UHD LED Wi-Fi 60Hz",
        category = "Eletrônicos",
        priceText = "R$ 2.499,00",
        postedAt = "há 2 horas",
        productURL = "https://mercadolivre.com.br/p/1",
        coupons = listOf("FRETE GRÁTIS", "10% OFF")
    ),
    ProductModel(
        imageURL = "https://picsum.photos/seed/headphone/800/450",
        marketplace = "Amazon",
        title = "Fone de Ouvido Bluetooth com Cancelamento de Ruído",
        category = "Áudio",
        priceText = "R$ 349,90",
        postedAt = "há 5 horas",
        productURL = "https://amazon.com.br/dp/2",
        coupons = listOf("CUPOM: SOM20")
    ),
    ProductModel(
        imageURL = "https://picsum.photos/seed/airfryer/800/450",
        marketplace = "Shopee",
        title = "Air Fryer Digital 5L Antiaderente 1500W",
        category = "Cozinha",
        priceText = "R$ 289,99",
        postedAt = "há 1 dia",
        productURL = "https://shopee.com.br/p/3",
        coupons = listOf("R$ 20 OFF")
    ),
    ProductModel(
        imageURL = "https://picsum.photos/seed/tenis/800/450",
        marketplace = "Netshoes",
        title = "Tênis de Corrida Masculino Amortecido",
        category = "Esporte",
        priceText = "R$ 199,90",
        postedAt = "há 1 dia",
        productURL = "https://netshoes.com.br/p/4",
        coupons = emptyList()
    )
)

@Composable
@Preview(name = "HomeScreenContent", showBackground = true)
fun HomeScreenPreview() {
    TomapromoAppTheme(darkTheme = true) { HomeScreenContent(sampleProducts) }
}