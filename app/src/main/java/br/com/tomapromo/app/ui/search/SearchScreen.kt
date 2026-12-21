package br.com.tomapromo.app.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.com.tomapromo.app.R
import br.com.tomapromo.app.ui.home.models.ProductModel
import br.com.tomapromo.app.ui.theme.TomapromoAppTheme
import br.com.tomapromo.app.ui.theme.TomapromoBlack
import br.com.tomapromo.app.ui.theme.TomapromoGray
import br.com.tomapromo.app.ui.theme.TomapromoOrange
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onProductSelected: () -> Unit,
    vm: SearchScreenViewModel = koinViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    SearchScreenContent(
        uiState = uiState,
        onQueryChange = vm::updateQuery,
        onRetry = vm::retry,
        onBackClick = onBackClick,
        onProductSelected = { product ->
            vm.offerFor(product.productURL)?.let { offer ->
                vm.selectOffer(offer)
                onProductSelected()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreenContent(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onBackClick: () -> Unit,
    onProductSelected: (ProductModel) -> Unit = {}
) {
    Scaffold(
        containerColor = TomapromoBlack,
        topBar = {
            TopAppBar(
                title = { Text("Buscar promoções", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = TomapromoBlack)
            )
        }
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text("O que você procura?") },
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = null
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLabelColor = TomapromoGray.copy(alpha = 0.65f),
                    unfocusedLabelColor = TomapromoGray.copy(alpha = 0.65f),
                    focusedPlaceholderColor = TomapromoGray.copy(alpha = 0.65f),
                    unfocusedPlaceholderColor = TomapromoGray.copy(alpha = 0.65f),
                    focusedLeadingIconColor = TomapromoOrange,
                    unfocusedLeadingIconColor = TomapromoGray.copy(alpha = 0.65f),
                    focusedBorderColor = TomapromoOrange,
                    unfocusedBorderColor = TomapromoGray,
                    cursorColor = TomapromoOrange
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onQueryChange(uiState.query) })
            )

            when {
                uiState.isLoading -> SearchLoadingState()
                uiState.error != null -> SearchMessageState(
                    title = "Não foi possível buscar",
                    description = uiState.error,
                    actionLabel = "Tentar novamente",
                    onAction = onRetry
                )
                uiState.results.isNotEmpty() -> SearchResultsGrid(
                    products = uiState.results,
                    onProductSelected = onProductSelected
                )
                uiState.hasSearched -> SearchMessageState(
                    title = "Nenhuma promoção encontrada",
                    description = "Tente buscar por outro produto ou marca."
                )
                uiState.query.isBlank() -> SearchMessageState(
                    title = "Encontre sua próxima oferta",
                    description = "Digite o nome de um produto para começar."
                )
                else -> SearchLoadingState()
            }
        }
    }
}

@Composable
private fun SearchResultsGrid(
    products: List<ProductModel>,
    onProductSelected: (ProductModel) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(3.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        items(products) { product ->
            SearchResultCard(
                product = product,
                modifier = Modifier.clickable { onProductSelected(product) }
            )
        }
    }
}

@Composable
fun SearchResultCard(product: ProductModel, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp)
            .background(Color(0xFF1B1B1B), RoundedCornerShape(12.dp))
            .padding(9.dp)
    ) {
        Text(
            text = product.title,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = product.priceText,
            color = TomapromoOrange,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}

@Composable
private fun SearchLoadingState() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = TomapromoOrange)
    }
}

@Composable
private fun SearchMessageState(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            description,
            color = TomapromoGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        if (actionLabel != null) {
            Text(
                text = actionLabel,
                color = TomapromoOrange,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp).clickable(onClick = onAction)
            )
        }
    }
}


@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    TomapromoAppTheme(darkTheme = true) {
            SearchScreenContent(
            uiState = SearchUiState(),
            onQueryChange = {},
            onRetry = {},
            onBackClick = {},
            onProductSelected = {}
        )
    }
}
