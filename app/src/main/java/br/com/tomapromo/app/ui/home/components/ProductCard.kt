package br.com.tomapromo.app.ui.home.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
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
import br.com.tomapromo.app.ui.theme.TomapromoDivider
import br.com.tomapromo.app.ui.theme.TomapromoGray
import br.com.tomapromo.app.ui.theme.TomapromoOrange
import br.com.tomapromo.app.ui.theme.TomapromoSurface
import coil3.compose.AsyncImage

/**
 * Full-bleed promotion slide: the product image fills the card and the details sit
 * on a gradient scrim at the bottom, one offer per screen.
 */
@Composable
fun ProductCard(
    productModel: ProductModel,
    modifier: Modifier = Modifier,
    initiallyCouponsExpanded: Boolean = false,
    onOfferClick: (String) -> Unit = {}
) {
    var couponsVisible by rememberSaveable(productModel.productURL) {
        mutableStateOf(initiallyCouponsExpanded)
    }

    Card(
        modifier = modifier.fillMaxSize(),
        shape = RectangleShape,
        colors = CardDefaults.cardColors(
            containerColor = TomapromoCard,
            contentColor = Color.White
        )
    ) {
        Box(modifier = Modifier.fillMaxSize().background(TomapromoSurface)) {

            AsyncImage(
                model = productModel.imageURL,
                contentDescription = productModel.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Keeps the overlaid text legible over bright product shots.
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.35f to Color.Transparent,
                            0.62f to TomapromoCard.copy(alpha = 0.55f),
                            1f to TomapromoCard.copy(alpha = 0.96f)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars)
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.Bottom
            ) {

                // Marketplace pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(TomapromoSurface)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = productModel.title,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = productModel.category,
                    color = TomapromoGray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Price + Coupons toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = productModel.priceText,
                        color = TomapromoOrange,
                        fontSize = 24.sp,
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

                Spacer(modifier = Modifier.height(14.dp))

                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(TomapromoDivider)
                )

                Spacer(modifier = Modifier.height(14.dp))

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
            .padding(horizontal = 12.dp, vertical = 6.dp),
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
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        coupons.forEach { coupon ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(TomapromoSurface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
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
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Ver Oferta",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_outward),
                contentDescription = "Abrir oferta",
                modifier = Modifier.size(16.dp),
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

@Preview(name = "Product Card", showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
fun ProductCardPreview() {
    TomapromoAppTheme {
        ProductCard(
            productModel = ProductCardPreviewModel
        )
    }
}

@Preview(
    name = "Product Card (Cupons abertos)",
    showBackground = true,
    device = "spec:width=411dp,height=891dp"
)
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
