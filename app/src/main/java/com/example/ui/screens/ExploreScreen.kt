package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Coupon
import com.example.data.model.Product
import com.example.data.model.Store
import com.example.ui.components.EzyYoTopHeader
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyStar
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

@Composable
fun ExploreScreen(
    products: List<Product>,
    stores: List<Store>,
    coupons: List<Coupon>,
    favoriteIds: Set<String>,
    cartCount: Int,
    unreadNotifications: Int,
    onNotificationsClick: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onFavoriteToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onApplyCouponQuick: (String) -> Unit
) {
    var selectedStoreId by remember { mutableStateOf<String?>(null) }
    var onlyDeals by remember { mutableStateOf(false) }

    val approvedStores = remember(stores) { stores.filter { it.status == "APPROVED" } }
    val activeCoupons = remember(coupons) { coupons.filter { it.active } }

    val displayedProducts = remember(products, selectedStoreId, onlyDeals) {
        products.filter { p ->
            p.status == "ACTIVE" &&
                (selectedStoreId == null || p.storeId == selectedStoreId) &&
                (!onlyDeals || p.flashDeal || p.discountPercent >= 20)
        }.sortedByDescending { it.discountPercent }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        EzyYoTopHeader(
            title = "Keşfet",
            cartCount = cartCount,
            unreadNotifications = unreadNotifications,
            onSearchClick = {},
            onNotificationsClick = onNotificationsClick,
            onCartClick = onCartClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Active Coupon Deals Strip
            if (activeCoupons.isNotEmpty()) {
                item(key = "coupons_header") {
                    SectionHeader(title = "Aktif Kampanya Kuponları")
                }
                item(key = "coupons_rail") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(activeCoupons, key = { it.id }) { coupon ->
                            Surface(
                                modifier = Modifier
                                    .width(220.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onApplyCouponQuick(coupon.code) },
                                shape = RoundedCornerShape(14.dp),
                                color = EzyWhite,
                                border = BorderStroke(1.dp, EzyOrange.copy(alpha = 0.4f))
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
                                        Icon(
                                            Icons.Rounded.LocalOffer,
                                            contentDescription = null,
                                            tint = EzyOrange
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "%${coupon.discountPercent} İndirim",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = EzyOrange
                                        )
                                        Text(
                                            text = "Kod: ${coupon.code}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = EzyTextPrimary
                                        )
                                        Text(
                                            text = "${coupon.minOrderAmount.toInt()} TL üzeri · Uygula",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EzyTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Featured Verified Stores
            item(key = "stores_title") {
                SectionHeader(title = "Doğrulanmış Mağazalar")
            }
            item(key = "stores_list") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(approvedStores, key = { it.id }) { store ->
                        val isSelected = selectedStoreId == store.id
                        Surface(
                            modifier = Modifier
                                .width(204.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    selectedStoreId = if (isSelected) null else store.id
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) EzyOrangeSoft else EzyWhite,
                            border = BorderStroke(
                                if (isSelected) 1.5.dp else 1.dp,
                                if (isSelected) EzyOrange else EzyDivider
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) EzyOrange else EzyOrangeSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Rounded.Storefront,
                                            contentDescription = null,
                                            tint = if (isSelected) EzyWhite else EzyOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = store.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = EzyTextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(Modifier.width(3.dp))
                                            Icon(
                                                Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = EzyOrange,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = EzyStar,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(Modifier.width(2.dp))
                                            Text(
                                                text = "${store.rating} · ${store.city}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EzyTextSecondary
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = store.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EzyTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Filter Pills
            item(key = "explore_filters") {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !onlyDeals && selectedStoreId == null,
                        onClick = {
                            onlyDeals = false
                            selectedStoreId = null
                        },
                        label = { Text("Tümü") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EzyOrange,
                            selectedLabelColor = EzyWhite
                        )
                    )
                    FilterChip(
                        selected = onlyDeals,
                        onClick = { onlyDeals = !onlyDeals },
                        label = { Text("Yüksek İndirim (%20+)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EzyOrange,
                            selectedLabelColor = EzyWhite
                        )
                    )
                }
            }

            items(displayedProducts.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { product ->
                        ProductCard(
                            product = product,
                            isFavorite = favoriteIds.contains(product.id),
                            onProductClick = { onProductClick(product.id) },
                            onFavoriteClick = { onFavoriteToggle(product) },
                            onAddToCartClick = { onAddToCart(product) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
