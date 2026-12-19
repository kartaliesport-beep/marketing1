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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.Product
import com.example.ui.components.EmptyStateView
import com.example.ui.components.EzyYoTopHeader
import com.example.ui.components.ProductCard
import com.example.ui.components.categoryIconForKey
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

private enum class SortOption(val labelTr: String) {
    POPULAR("Önerilen"),
    PRICE_ASC("En Düşük Fiyat"),
    PRICE_DESC("En Yüksek Fiyat"),
    DISCOUNT("En Çok İndirim")
}

@Composable
fun CategoriesScreen(
    categories: List<Category>,
    products: List<Product>,
    selectedCategoryId: String?,
    searchQuery: String,
    favoriteIds: Set<String>,
    cartCount: Int,
    unreadNotifications: Int,
    onSelectCategory: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onCartClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onFavoriteToggle: (Product) -> Unit,
    onAddToCart: (Product) -> Unit
) {
    var sortOption by remember { mutableStateOf(SortOption.POPULAR) }
    val activeCategories = remember(categories) { categories.filter { it.active } }

    val filteredProducts = remember(products, selectedCategoryId, searchQuery, sortOption) {
        val base = products.filter { p ->
            p.status == "ACTIVE" &&
                (selectedCategoryId == null || p.categoryId == selectedCategoryId) &&
                (searchQuery.isBlank() ||
                    p.title.contains(searchQuery, ignoreCase = true) ||
                    p.storeName.contains(searchQuery, ignoreCase = true) ||
                    p.categoryName.contains(searchQuery, ignoreCase = true))
        }
        when (sortOption) {
            SortOption.POPULAR -> base.sortedByDescending { it.rating * 10 + it.reviewCount / 100.0 }
            SortOption.PRICE_ASC -> base.sortedBy { it.price }
            SortOption.PRICE_DESC -> base.sortedByDescending { it.price }
            SortOption.DISCOUNT -> base.sortedByDescending { it.discountPercent }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EzyBackground)
    ) {
        EzyYoTopHeader(
            title = "Kategoriler",
            cartCount = cartCount,
            unreadNotifications = unreadNotifications,
            onSearchClick = {},
            onNotificationsClick = onNotificationsClick,
            onCartClick = onCartClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Search Field
            item(key = "search_input") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                        .testTag("categories_search_input"),
                    placeholder = { Text("Ürün, kategori veya mağaza ara...") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = "Ara", tint = EzyOrange)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Temizle")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = EzyWhite,
                        unfocusedContainerColor = EzyWhite,
                        focusedBorderColor = EzyOrange,
                        unfocusedBorderColor = EzyDivider
                    )
                )
            }

            // Category Selector Chips / Grid
            if (selectedCategoryId == null && searchQuery.isBlank()) {
                item(key = "cat_grid_title") {
                    Text(
                        text = "Tüm Kategoriler (${activeCategories.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = EzyTextPrimary,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                items(activeCategories.chunked(3), key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { cat ->
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(94.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectCategory(cat.id) }
                                    .testTag("category_tile_${cat.id}"),
                                shape = RoundedCornerShape(14.dp),
                                color = EzyWhite,
                                border = BorderStroke(1.dp, EzyDivider)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(EzyOrangeSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = categoryIconForKey(cat.iconKey),
                                            contentDescription = cat.name,
                                            tint = EzyOrange,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = cat.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EzyTextPrimary,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                // Horizontal Category Switcher when filtered
                item(key = "cat_filter_rail") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = selectedCategoryId == null,
                                onClick = { onSelectCategory(null) },
                                label = { Text("Tümü") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EzyOrange,
                                    selectedLabelColor = EzyWhite
                                )
                            )
                        }
                        items(activeCategories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategoryId == cat.id,
                                onClick = { onSelectCategory(if (selectedCategoryId == cat.id) null else cat.id) },
                                label = { Text(cat.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EzyOrange,
                                    selectedLabelColor = EzyWhite
                                )
                            )
                        }
                    }
                }
            }

            // Sort Chips
            item(key = "sort_rail") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(SortOption.entries) { option ->
                        FilterChip(
                            selected = sortOption == option,
                            onClick = { sortOption = option },
                            label = { Text(option.labelTr) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EzyOrangeSoft,
                                selectedLabelColor = EzyOrange
                            )
                        )
                    }
                }
            }

            item(key = "result_count") {
                Text(
                    text = "${filteredProducts.size} ürün listeleniyor",
                    style = MaterialTheme.typography.labelMedium,
                    color = EzyTextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (filteredProducts.isEmpty()) {
                item(key = "empty_search") {
                    EmptyStateView(
                        icon = Icons.Rounded.SearchOff,
                        title = "Sonuç Bulunamadı",
                        subtitle = "Arama kelimenizi veya seçili kategoriyi değiştirerek tekrar deneyin.",
                        actionLabel = "Filtreleri Temizle",
                        onAction = {
                            onSearchQueryChange("")
                            onSelectCategory(null)
                        }
                    )
                }
            } else {
                items(filteredProducts.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { pair ->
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
}
