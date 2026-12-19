package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Banner
import com.example.data.model.Category
import com.example.data.model.GlobalSettings
import com.example.data.model.Product
import com.example.data.model.Store
import com.example.ui.components.EzyYoTopHeader
import com.example.ui.components.ProductCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.categoryIconForKey
import com.example.ui.components.drawableForKey
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyStar
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    banners: List<Banner>,
    categories: List<Category>,
    products: List<Product>,
    stores: List<Store>,
    recentlyViewedIds: List<String>,
    favoriteIds: Set<String>,
    settings: GlobalSettings,
    cartCount: Int,
    unreadNotifications: Int,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onCartClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onFavoriteToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onSeeAllCategories: () -> Unit,
    onSeeAllExplore: () -> Unit
) {
    val activeProducts = remember(products) { products.filter { it.status == "ACTIVE" } }
    val flashDeals = remember(activeProducts) { activeProducts.filter { it.flashDeal } }
    val bestSellers = remember(activeProducts) { activeProducts.filter { it.bestSeller } }
    val newArrivals = remember(activeProducts) { activeProducts.filter { it.newArrival } }
    val discounted = remember(activeProducts) {
        activeProducts.filter { it.discountPercent >= 15 }.sortedByDescending { it.discountPercent }
    }
    val recentlyViewed = remember(activeProducts, recentlyViewedIds) {
        recentlyViewedIds.mapNotNull { id -> activeProducts.firstOrNull { it.id == id } }
    }
    val approvedStores = remember(stores) { stores.filter { it.status == "APPROVED" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        EzyYoTopHeader(
            cartCount = cartCount,
            unreadNotifications = unreadNotifications,
            onSearchClick = onSearchClick,
            onNotificationsClick = onNotificationsClick,
            onCartClick = onCartClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (settings.announcementText.isNotBlank()) {
                item(key = "announcement") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = EzyOrangeSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = EzyOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = settings.announcementText,
                                style = MaterialTheme.typography.labelMedium,
                                color = EzyTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Campaign Banner Carousel
            if (banners.isNotEmpty()) {
                item(key = "banners") {
                    BannerCarousel(
                        banners = banners.filter { it.active },
                        onBannerClick = { banner ->
                            if (banner.categoryId.isNotBlank()) onCategoryClick(banner.categoryId)
                        }
                    )
                }
            }

            // Categories Horizontal Rail
            item(key = "categories") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeader(
                        title = "Kategoriler",
                        actionText = "Tümü",
                        onActionClick = onSeeAllCategories
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categories.filter { it.active }, key = { it.id }) { cat ->
                            Column(
                                modifier = Modifier
                                    .width(74.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onCategoryClick(cat.id) }
                                    .padding(vertical = 4.dp)
                                    .testTag("home_cat_${cat.id}"),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    modifier = Modifier.size(54.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    color = EzyWhite,
                                    border = BorderStroke(1.dp, EzyDivider)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = categoryIconForKey(cat.iconKey),
                                            contentDescription = cat.name,
                                            tint = EzyOrange,
                                            modifier = Modifier.size(25.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = cat.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EzyTextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Flash Deals (Günün Fırsatları)
            if (flashDeals.isNotEmpty()) {
                item(key = "flash_deals") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(EzyOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = EzyWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Günün Fırsatları",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = EzyTextPrimary
                                )
                            }
                            Text(
                                text = "Sınırlı Stok",
                                style = MaterialTheme.typography.labelMedium,
                                color = EzyOrange
                            )
                        }
                        ProductRail(
                            products = flashDeals,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onFavoriteToggle = onFavoriteToggle,
                            onAddToCart = onAddToCart
                        )
                    }
                }
            }

            // Recommended Stores (Önerilen Mağazalar)
            if (approvedStores.isNotEmpty()) {
                item(key = "stores") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Önerilen Mağazalar",
                            actionText = "Keşfet",
                            onActionClick = onSeeAllExplore
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(approvedStores, key = { it.id }) { store ->
                                StoreMiniCard(
                                    store = store,
                                    onClick = { onSeeAllExplore() }
                                )
                            }
                        }
                    }
                }
            }

            // Best Sellers (Çok Satan Ürünler)
            if (bestSellers.isNotEmpty()) {
                item(key = "best_sellers") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Çok Satan Ürünler",
                            actionText = "Tümü",
                            onActionClick = onSeeAllExplore
                        )
                        ProductRail(
                            products = bestSellers,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onFavoriteToggle = onFavoriteToggle,
                            onAddToCart = onAddToCart
                        )
                    }
                }
            }

            // New Arrivals (Yeni Gelen Ürünler)
            if (newArrivals.isNotEmpty()) {
                item(key = "new_arrivals") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(
                            title = "Yeni Gelenler",
                            actionText = "Tümü",
                            onActionClick = onSeeAllExplore
                        )
                        ProductRail(
                            products = newArrivals,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onFavoriteToggle = onFavoriteToggle,
                            onAddToCart = onAddToCart
                        )
                    }
                }
            }

            // Discounted Products (İndirimli Ürünler)
            if (discounted.isNotEmpty()) {
                item(key = "discounted") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "İndirimli Ürünler")
                        ProductRail(
                            products = discounted,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onFavoriteToggle = onFavoriteToggle,
                            onAddToCart = onAddToCart
                        )
                    }
                }
            }

            // Recently Viewed (Son Görüntülenen Ürünler)
            if (recentlyViewed.isNotEmpty()) {
                item(key = "recently_viewed") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SectionHeader(title = "Son Görüntülenenler")
                        ProductRail(
                            products = recentlyViewed,
                            favoriteIds = favoriteIds,
                            onProductClick = onProductClick,
                            onFavoriteToggle = onFavoriteToggle,
                            onAddToCart = onAddToCart
                        )
                    }
                }
            }

            // For You (Sana Özel 2-Column Grid inside LazyColumn)
            item(key = "for_you_header") {
                SectionHeader(title = "Sana Özel Ürünler")
            }

            val rows = activeProducts.chunked(2)
            items(rows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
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
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BannerCarousel(
    banners: List<Banner>,
    onBannerClick: (Banner) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })
    LaunchedEffect(banners.size) {
        if (banners.size > 1) {
            while (true) {
                delay(4500L)
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val banner = banners[page]
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp)
                    .clickable { onBannerClick(banner) }
                    .testTag("banner_card_${banner.id}"),
                shape = RoundedCornerShape(18.dp),
                color = EzyWhite,
                border = BorderStroke(1.dp, EzyDivider)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(drawableForKey(banner.imageKey)),
                        contentDescription = banner.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(18.dp)
                            .fillMaxWidth(0.55f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (banner.badge.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = EzyOrange
                            ) {
                                Text(
                                    text = banner.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EzyWhite,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = EzyTextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = EzyTextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(banners.size) { idx ->
                val selected = pagerState.currentPage == idx
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (selected) 18.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (selected) EzyOrange else EzyDivider)
                )
            }
        }
    }
}

@Composable
private fun ProductRail(
    products: List<Product>,
    favoriteIds: Set<String>,
    onProductClick: (String) -> Unit,
    onFavoriteToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                isFavorite = favoriteIds.contains(product.id),
                onProductClick = { onProductClick(product.id) },
                onFavoriteClick = { onFavoriteToggle(product) },
                onAddToCartClick = { onAddToCart(product) },
                modifier = Modifier.width(168.dp)
            )
        }
    }
}

@Composable
private fun StoreMiniCard(store: Store, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .width(172.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = EzyWhite,
        border = BorderStroke(1.dp, EzyDivider)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(EzyOrangeSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = EzyOrange,
                    modifier = Modifier.size(22.dp)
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
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = null,
                        tint = EzyOrange,
                        modifier = Modifier.size(13.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = EzyStar,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "${store.rating} · ${store.city}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EzyTextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
