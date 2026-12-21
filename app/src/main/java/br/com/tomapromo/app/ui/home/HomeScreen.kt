package br.com.tomapromo.app.ui.home

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.tomapromo.app.R
import br.com.tomapromo.app.ui.home.components.ProductCard
import br.com.tomapromo.app.ui.home.models.ProductModel
import br.com.tomapromo.app.ui.theme.TomapromoAppTheme
import br.com.tomapromo.app.ui.theme.TomapromoBlack
import br.com.tomapromo.app.ui.theme.TomapromoGray
import br.com.tomapromo.app.ui.theme.TomapromoOrange
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onSearchClick: () -> Unit = {},
    vm: HomeScreenViewModel = koinViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val currentPagerPage by vm.currentPagerPage.collectAsStateWithLifecycle()
    val context = LocalContext.current

    HomeScreenContent(
        uiState = uiState,
        onProductClick = { product -> context.openOffer(product.productURL) },
        onRetry = vm::loadOffers,
        onLoadNextPage = vm::loadNextPage,
        initialPage = currentPagerPage,
        onPageChanged = vm::setCurrentPagerPage,
        onSearchClick = onSearchClick
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onProductClick: (ProductModel) -> Unit = {},
    onRetry: () -> Unit = {},
    onLoadNextPage: () -> Unit = {},
    initialPage: Int = 0,
    onPageChanged: (Int) -> Unit = {},
    onSearchClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TomapromoBlack)
    ) {
        when (uiState) {
            HomeUiState.Loading -> LoadingState()
            is HomeUiState.Error -> ErrorState(message = uiState.message, onRetry = onRetry)
            is HomeUiState.Content -> ProductContainer(
                products = uiState.products,
                searchProducts = uiState.searchProducts,
                selectionVersion = uiState.selectionVersion,
                isLoadingNextPage = uiState.isLoadingNextPage,
                nextPageError = uiState.nextPageError,
                initialPage = initialPage,
                onPageChanged = onPageChanged,
                onProductClick = onProductClick,
                onLoadNextPage = onLoadNextPage
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        0f to TomapromoBlack.copy(alpha = 0.72f),
                        0.4f to TomapromoBlack.copy(alpha = 0.34f),
                        1f to Color.Transparent
                    )
                )
        )

        IconButton(
            onClick = onSearchClick,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = "Buscar promoções",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun ProductContainer(
    products: List<ProductModel>,
    searchProducts: List<ProductModel>,
    selectionVersion: Int,
    isLoadingNextPage: Boolean,
    nextPageError: String?,
    initialPage: Int,
    onPageChanged: (Int) -> Unit,
    onProductClick: (ProductModel) -> Unit,
    onLoadNextPage: () -> Unit
) {
    val displayProducts = (searchProducts + products).distinctBy(ProductModel::productURL)
    if (displayProducts.isEmpty()) {
        MessageState(
            title = "Nenhuma promoção por aqui",
            description = "Assim que novas ofertas forem publicadas, elas aparecem nesta tela."
        )
        return
    }

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, displayProducts.lastIndex)
    ) {
        displayProducts.size + if (isLoadingNextPage || nextPageError != null) 1 else 0
    }

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collectLatest(onPageChanged)
    }

    LaunchedEffect(selectionVersion) {
        if (selectionVersion > 0) pagerState.scrollToPage(0)
    }

    LaunchedEffect(pagerState.currentPage, displayProducts.size) {
        if (pagerState.currentPage >= displayProducts.lastIndex - 2) {
            onLoadNextPage()
        }
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize(),
        flingBehavior = PagerDefaults.flingBehavior(
            state = pagerState,
            pagerSnapDistance = PagerSnapDistance.atMost(1)
        )
    ) { page ->
        if (page < displayProducts.size) {
            ProductCard(
                productModel = displayProducts[page],
                modifier = Modifier.fillMaxSize(),
                onOfferClick = { onProductClick(displayProducts[page]) }
            )
        } else if (isLoadingNextPage) {
            LoadingState()
        } else {
            NextPageErrorState(
                message = nextPageError.orEmpty(),
                onRetry = onLoadNextPage
            )
        }
    }
}

/**
 * Hands the offer's marketplace URL to the system so it opens in the default browser.
 * Links resolve through the API's `/go/{id}` redirect.
 */
private fun Context.openOffer(url: String) {
    if (url.isBlank()) return

    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    runCatching { startActivity(intent) }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = TomapromoOrange)
    }
}

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Ops!",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                color = TomapromoGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TomapromoOrange,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(text = "Tentar novamente", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun NextPageErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = message,
                color = TomapromoGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = TomapromoOrange,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
            ) {
                Text(text = "Tentar novamente", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MessageState(title: String, description: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                color = TomapromoGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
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
        postedAt = "Há 2 horas",
        productURL = "https://mercadolivre.com.br/p/1",
        coupons = listOf("FRETE GRÁTIS", "10% OFF")
    ),
    ProductModel(
        imageURL = "https://picsum.photos/seed/headphone/800/450",
        marketplace = "Amazon",
        title = "Fone de Ouvido Bluetooth com Cancelamento de Ruído",
        category = "Áudio",
        priceText = "R$ 349,90",
        postedAt = "Há 5 horas",
        productURL = "https://amazon.com.br/dp/2",
        coupons = listOf("CUPOM: SOM20")
    ),
    ProductModel(
        imageURL = "https://picsum.photos/seed/airfryer/800/450",
        marketplace = "Shopee",
        title = "Air Fryer Digital 5L Antiaderente 1500W",
        category = "Cozinha",
        priceText = "R$ 289,99",
        postedAt = "Há 1 dia",
        productURL = "https://shopee.com.br/p/3",
        coupons = listOf("R$ 20 OFF")
    ),
    ProductModel(
        imageURL = "https://picsum.photos/seed/tenis/800/450",
        marketplace = "Netshoes",
        title = "Tênis de Corrida Masculino Amortecido",
        category = "Esporte",
        priceText = "R$ 199,90",
        postedAt = "Há 1 dia",
        productURL = "https://netshoes.com.br/p/4",
        coupons = emptyList()
    )
)

@Composable
@Preview(name = "Home - Conteúdo", showBackground = true)
fun HomeScreenPreview() {
    TomapromoAppTheme(darkTheme = true) {
        HomeScreenContent(HomeUiState.Content(sampleProducts))
    }
}

@Composable
@Preview(name = "Home - Carregando", showBackground = true)
fun HomeScreenLoadingPreview() {
    TomapromoAppTheme(darkTheme = true) {
        HomeScreenContent(HomeUiState.Loading)
    }
}

@Composable
@Preview(name = "Home - Erro", showBackground = true)
fun HomeScreenErrorPreview() {
    TomapromoAppTheme(darkTheme = true) {
        HomeScreenContent(HomeUiState.Error("Sem conexão. Verifique sua internet e tente novamente."))
    }
}
