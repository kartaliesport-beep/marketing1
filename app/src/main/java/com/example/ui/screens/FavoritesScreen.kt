package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.FavoriteItem
import com.example.data.model.Product
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EzyYoTopHeader
import com.example.ui.components.ProductVisual
import com.example.ui.components.formatTry
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItem>,
    products: List<Product>,
    cartCount: Int,
    unreadNotifications: Int,
    onNotificationsClick: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onRemoveFavorite: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBrowseClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        EzyYoTopHeader(
            title = "Favorilerim",
            cartCount = cartCount,
            unreadNotifications = unreadNotifications,
            onSearchClick = {},
            onNotificationsClick = onNotificationsClick,
            onCartClick = onCartClick
        )

        if (favorites.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.FavoriteBorder,
                title = "Favori Listeniz Boş",
                subtitle = "Beğendiğiniz ürünleri kalp ikonuna dokunarak buraya kaydedebilirsiniz.",
                actionLabel = "Alışverişe Başla",
                onAction = onBrowseClick
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.productId }) { fav ->
                    val matchingProduct = products.firstOrNull { it.id == fav.productId }
                        ?: Product(
                            id = fav.productId,
                            title = fav.title,
                            storeName = fav.storeName,
                            price = fav.price,
                            oldPrice = fav.oldPrice,
                            imageKey = fav.imageKey
                        )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onProductClick(fav.productId) },
                        shape = RoundedCornerShape(14.dp),
                        color = EzyWhite,
                        border = BorderStroke(1.dp, EzyDivider)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProductVisual(
                                imageKey = fav.imageKey,
                                imageUrl = matchingProduct.imageUrl,
                                contentDescription = fav.title,
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fav.storeName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EzyTextSecondary
                                )
                                Text(
                                    text = fav.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = EzyTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatTry(fav.price),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = EzyOrange
                                    )
                                    if (fav.oldPrice > fav.price) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = formatTry(fav.oldPrice),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                textDecoration = TextDecoration.LineThrough
                                            ),
                                            color = EzyTextSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = { onAddToCart(matchingProduct) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EzyOrange,
                                            contentColor = EzyWhite
                                        )
                                    ) {
                                        Icon(
                                            Icons.Rounded.AddShoppingCart,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("Sepete Ekle", style = MaterialTheme.typography.labelMedium)
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    IconButton(onClick = { onRemoveFavorite(matchingProduct) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Favoriden Kaldır",
                                            tint = EzyTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
