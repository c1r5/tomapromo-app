package br.com.tomapromo.app.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.tomapromo.app.R
import br.com.tomapromo.app.ui.home.models.ProductModel
import br.com.tomapromo.app.ui.theme.TomapromoAppTheme
import br.com.tomapromo.app.ui.theme.TomapromoCard
import br.com.tomapromo.app.ui.theme.TomapromoCardOutline
import br.com.tomapromo.app.ui.theme.TomapromoDivider
import br.com.tomapromo.app.ui.theme.TomapromoGray
import br.com.tomapromo.app.ui.theme.TomapromoOrange
import br.com.tomapromo.app.ui.theme.TomapromoSurface
import coil3.compose.AsyncImage

@Composable
fun ProductCard(
    productModel: ProductModel,
    modifier: Modifier = Modifier,
    initiallyCouponsExpanded: Boolean = false,
    onOfferClick: (String) -> Unit = {}
) {
    var couponsVisible by remember { mutableStateOf(initiallyCouponsExpanded) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = TomapromoCard,
            contentColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        border = BorderStroke(1.dp, TomapromoCardOutline)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // Image
            AsyncImage(
                model = productModel.imageURL,
                contentDescription = productModel.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(TomapromoSurface)
            )

            Column(modifier = Modifier.padding(16.dp)) {

                // Marketplace pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(TomapromoSurface)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = productModel.marketplace,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Title
                Text(
                    text = productModel.title,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Category
                Text(
                    text = productModel.category,
                    color = TomapromoGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Price + Coupons toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = productModel.priceText,
                        color = TomapromoOrange,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    CouponsToggle(
                        expanded = couponsVisible,
                        onClick = { couponsVisible = !couponsVisible }
                    )
                }

                AnimatedVisibility(
                    visible = couponsVisible,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    CouponList(coupons = productModel.coupons)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Divider
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(TomapromoDivider)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Footer: postedAt + OfferButton
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = productModel.postedAt,
                        color = TomapromoGray,
                        fontSize = 12.sp
                    )

                    GotoOfferButton(
                        onClick = { onOfferClick(productModel.productURL) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CouponsToggle(
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .border(
                width = 1.dp,
                color = TomapromoOrange,
                shape = RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Cupons",
            color = TomapromoOrange,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
            painter = painterResource(id = R.drawable.ic_chevron_down),
            contentDescription = null,
            tint = TomapromoOrange,
            modifier = Modifier
                .size(14.dp)
                .rotate(if (expanded) 180f else 0f)
        )
    }
}

@Composable
private fun CouponList(
    coupons: List<String>,
    modifier: Modifier = Modifier
) {
    if (coupons.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        coupons.forEach { coupon ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(TomapromoSurface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = coupon,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Copiar",
                    color = TomapromoGray,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun GotoOfferButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = TomapromoOrange,
            contentColor = Color.White
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Ver Oferta",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_outward),
                contentDescription = "Abrir oferta",
                modifier = Modifier.size(14.dp),
                tint = Color.White
            )
        }
    }
}

@Preview(name = "Go to Offer Button")
@Composable
fun GotoOfferButtonPreview() {
    TomapromoAppTheme {
        GotoOfferButton {}
    }
}

@Preview(name = "Product Card")
@Composable
fun ProductCardPreview() {
    TomapromoAppTheme {
        ProductCard(
            productModel = ProductCardPreviewModel
        )
    }
}

@Preview(name = "Product Card (Cupons abertos)")
@Composable
fun ProductCardCouponsPreview() {
    TomapromoAppTheme {
        ProductCard(
            productModel = ProductCardPreviewModel,
            initiallyCouponsExpanded = true
        )
    }
}

private val ProductCardPreviewModel = ProductModel(
    imageURL = "https://api.tomapromo.com.br/images/d258329a-85c1-4d72-8290-d4810e8b6922",
    marketplace = "Magazine Luiza",
    title = "Smartphone Samsung Galaxy S23 128GB",
    category = "Eletrônicos",
    priceText = "R$ 2.999,00",
    postedAt = "Há 15 minutos",
    productURL = "https://api.tomapromo.com.br/go/0087bb44-529b-4796-ba40-1d0f448a7317",
    coupons = listOf("DESCONTO10", "FRETEGRATIS")
)
