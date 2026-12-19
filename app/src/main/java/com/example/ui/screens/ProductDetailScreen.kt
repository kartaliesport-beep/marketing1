package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.Product
import com.example.data.model.Review
import com.example.ui.components.ProductCard
import com.example.ui.components.ProductVisual
import com.example.ui.components.SectionHeader
import com.example.ui.components.formatTry
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyStar
import com.example.ui.theme.EzySuccess
import com.example.ui.theme.EzySuccessSoft
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

@Composable
fun ProductDetailScreen(
    product: Product,
    similarProducts: List<Product>,
    reviews: List<Review>,
    isFavorite: Boolean,
    favoriteIds: Set<String>,
    cartCount: Int,
    onBack: () -> Unit,
    onCartClick: () -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit,
    onSubmitReview: (Int, String) -> Unit,
    onProductClick: (String) -> Unit,
    onViewed: () -> Unit
) {
    var showReviewDialog by remember { mutableStateOf(false) }

    LaunchedEffect(product.id) {
        onViewed()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 86.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Image Area
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(EzyWhite)
                ) {
                    ProductVisual(
                        imageKey = product.imageKey,
                        imageUrl = product.imageUrl,
                        contentDescription = product.title,
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(EzyWhite.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Geri",
                                    tint = EzyTextPrimary
                                )
                            }
                        }

                        Row {
                            IconButton(onClick = { onToggleFavorite(product) }) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(EzyWhite.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favori",
                                        tint = if (isFavorite) EzyOrange else EzyTextPrimary
                                    )
                                }
                            }
                            IconButton(onClick = onCartClick) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(EzyWhite.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (cartCount > 0) {
                                                Badge(containerColor = EzyOrange, contentColor = EzyWhite) {
                                                    Text(cartCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Outlined.ShoppingCart,
                                            contentDescription = "Sepet",
                                            tint = EzyTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (product.discountPercent > 0) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                            shape = RoundedCornerShape(8.dp),
                            color = EzyOrange
                        ) {
                            Text(
                                text = "%${product.discountPercent} İndirim",
                                style = MaterialTheme.typography.labelLarge,
                                color = EzyWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Title & Price Card
            item(key = "info_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = EzyWhite
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${product.categoryName} · ${product.storeName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EzyOrange
                        )
                        Text(
                            text = product.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = EzyTextPrimary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(5) { idx ->
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = if (idx < product.rating.toInt()) EzyStar else EzyDivider,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${product.rating} · ${product.reviewCount + reviews.size} değerlendirme",
                                style = MaterialTheme.typography.bodySmall,
                                color = EzyTextSecondary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = formatTry(product.price),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = EzyOrange
                            )
                            if (product.oldPrice > product.price) {
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = formatTry(product.oldPrice),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = EzyTextSecondary
                                )
                            }
                        }

                        HorizontalDivider(color = EzyDivider, modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = EzySuccess,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = product.shippingInfo,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EzySuccess
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (product.stock > 0) EzySuccessSoft else EzyOrangeSoft
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (product.stock > 0) EzySuccess else EzyOrange,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = if (product.stock > 0) "Stokta (${product.stock})" else "Tükendi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (product.stock > 0) EzySuccess else EzyOrange
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Seller Card
            item(key = "seller_card") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = EzyWhite,
                    border = BorderStroke(1.dp, EzyDivider)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EzyOrangeSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = EzyOrange)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = product.storeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = EzyTextPrimary
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.Rounded.Verified,
                                    contentDescription = "Onaylı Satıcı",
                                    tint = EzyOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "EzyYo Onaylı Satıcı · Hızlı Kargo Garantisi",
                                style = MaterialTheme.typography.bodySmall,
                                color = EzyTextSecondary
                            )
                        }
                    }
                }
            }

            // Description
            item(key = "desc") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = EzyWhite
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ürün Açıklaması",
                            style = MaterialTheme.typography.titleLarge,
                            color = EzyTextPrimary
                        )
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = EzyTextPrimary
                        )
                    }
                }
            }

            // Reviews Section
            item(key = "reviews_section") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = EzyWhite
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Değerlendirmeler (${reviews.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = EzyTextPrimary
                            )
                            TextButton(
                                onClick = { showReviewDialog = true },
                                modifier = Modifier.testTag("write_review_button")
                            ) {
                                Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Yorum Yaz")
                            }
                        }

                        if (reviews.isEmpty()) {
                            Text(
                                text = "Bu ürün için ilk değerlendirmeyi siz yapın.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EzyTextSecondary
                            )
                        } else {
                            reviews.forEach { rev ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = EzyBackground
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = rev.userName,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EzyTextPrimary
                                            )
                                            Row {
                                                repeat(5) { idx ->
                                                    Icon(
                                                        Icons.Rounded.Star,
                                                        contentDescription = null,
                                                        tint = if (idx < rev.rating) EzyStar else EzyDivider,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = rev.comment,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = EzyTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Similar Products
            if (similarProducts.isNotEmpty()) {
                item(key = "similar_header") {
                    SectionHeader(title = "Benzer Ürünler")
                }
                item(key = "similar_rail") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(similarProducts, key = { it.id }) { p ->
                            ProductCard(
                                product = p,
                                isFavorite = favoriteIds.contains(p.id),
                                onProductClick = { onProductClick(p.id) },
                                onFavoriteClick = { onToggleFavorite(p) },
                                onAddToCartClick = { onAddToCart(p) },
                                modifier = Modifier.width(164.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sticky Bottom Action Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars),
            color = EzyWhite,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onBuyNow(product) },
                    enabled = product.stock > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("buy_now_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, EzyOrange),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EzyOrange)
                ) {
                    Text("Hemen Al", style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = { onAddToCart(product) },
                    enabled = product.stock > 0,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("detail_add_to_cart_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                ) {
                    Text("Sepete Ekle", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showReviewDialog) {
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            containerColor = EzyWhite,
            title = { Text("Ürünü Değerlendir") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (star in 1..5) {
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = "$star yıldız",
                                    tint = if (star <= rating) EzyStar else EzyDivider,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Yorumunuz") },
                        placeholder = { Text("Ürün hakkındaki deneyiminizi yazın...") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitReview(rating, comment)
                        showReviewDialog = false
                    },
                    enabled = comment.trim().length >= 3,
                    colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                ) {
                    Text("Gönder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("İptal")
                }
            }
        )
    }
}
