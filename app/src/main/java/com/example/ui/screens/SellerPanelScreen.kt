package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.Store
import com.example.ui.components.OrderStatusChip
import com.example.ui.components.formatTry
import com.example.ui.theme.EzyBackground
import com.example.ui.theme.EzyDivider
import com.example.ui.theme.EzyError
import com.example.ui.theme.EzyOrange
import com.example.ui.theme.EzyOrangeSoft
import com.example.ui.theme.EzySuccess
import com.example.ui.theme.EzyTextPrimary
import com.example.ui.theme.EzyTextSecondary
import com.example.ui.theme.EzyWhite

@Composable
fun SellerPanelScreen(
    currentUserId: String,
    myStore: Store?,
    categories: List<Category>,
    allProducts: List<Product>,
    sellerOrders: List<Order>,
    onBack: () -> Unit,
    onApplySeller: (String, String, String, String, String) -> Unit,
    onSaveProduct: (String?, String, String, Category, Double, Double, Long, String, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, String) -> Unit
) {
    val myProducts = remember(allProducts, currentUserId) {
        allProducts.filter { it.sellerId == currentUserId }
    }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }

    Scaffold(
        containerColor = EzyBackground,
        topBar = {
            Surface(color = EzyWhite, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                    Text("Satıcı Paneli", style = MaterialTheme.typography.titleLarge, color = EzyTextPrimary)
                }
            }
        },
        floatingActionButton = {
            if (myStore?.status == "APPROVED" && selectedTab == 0) {
                FloatingActionButton(
                    onClick = { editingProduct = null; showProductDialog = true },
                    containerColor = EzyOrange,
                    contentColor = EzyWhite
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Ürün Ekle")
                }
            }
        }
    ) { padding ->
        when {
            myStore == null -> {
                SellerApplicationForm(
                    categories = categories,
                    onSubmit = onApplySeller,
                    modifier = Modifier.padding(padding)
                )
            }
            myStore.status == "PENDING" -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Rounded.HourglassTop, contentDescription = null, tint = EzyOrange, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Başvurunuz İnceleniyor", style = MaterialTheme.typography.headlineSmall, color = EzyTextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${myStore.name} mağazanız yönetici onayı bekliyor. Onaylandıktan sonra ürün eklemeye başlayabilirsiniz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EzyTextSecondary
                    )
                }
            }
            else -> {
                val totalRevenue = sellerOrders.filter { it.status != "CANCELLED" }.sumOf { it.totalAmount }
                val netEarnings = totalRevenue * (1.0 - myStore.commissionRate / 100.0)

                Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                    // Store Header + Earnings Stats
                    Surface(color = EzyWhite, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Storefront, contentDescription = null, tint = EzyOrange)
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(myStore.name, style = MaterialTheme.typography.titleLarge)
                                    Text("${myStore.city} · Komisyon: %${myStore.commissionRate}", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SellerStatCard("Toplam Satış", formatTry(totalRevenue), Modifier.weight(1f))
                                SellerStatCard("Net Kazanç", formatTry(netEarnings), Modifier.weight(1f))
                                SellerStatCard("Sipariş", sellerOrders.size.toString(), Modifier.weight(0.7f))
                            }
                        }
                    }

                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = EzyWhite,
                        contentColor = EzyOrange
                    ) {
                        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Ürünlerim (${myProducts.size})") })
                        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Siparişler (${sellerOrders.size})") })
                    }

                    if (selectedTab == 0) {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (myProducts.isEmpty()) {
                                item {
                                    Text(
                                        "Henüz ürününüz yok. Sağ alttaki + butonundan ilk ürününüzü ekleyin.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EzyTextSecondary
                                    )
                                }
                            }
                            items(myProducts, key = { it.id }) { prod ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = EzyWhite,
                                    border = BorderStroke(1.dp, EzyDivider)
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prod.title, style = MaterialTheme.typography.titleSmall, color = EzyTextPrimary)
                                            Text("${prod.categoryName} · Stok: ${prod.stock}", style = MaterialTheme.typography.bodySmall, color = EzyTextSecondary)
                                            Text(formatTry(prod.price), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = EzyOrange)
                                        }
                                        IconButton(onClick = { editingProduct = prod; showProductDialog = true }) {
                                            Icon(Icons.Rounded.Edit, contentDescription = "Düzenle", tint = EzyTextSecondary)
                                        }
                                        IconButton(onClick = { onDeleteProduct(prod.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Sil", tint = EzyError)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(sellerOrders, key = { it.id }) { order ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = EzyWhite,
                                    border = BorderStroke(1.dp, EzyDivider)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("${order.customerName} · ${order.trackingCode}", style = MaterialTheme.typography.titleSmall)
                                            OrderStatusChip(order.status)
                                        }
                                        Text(formatTry(order.totalAmount), style = MaterialTheme.typography.titleMedium, color = EzyOrange)
                                        if (order.status != "CANCELLED" && order.status != "DELIVERED") {
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                listOf(OrderStatus.PREPARING, OrderStatus.SHIPPED, OrderStatus.DELIVERED).forEach { st ->
                                                    item {
                                                        OutlinedButton(
                                                            onClick = { onUpdateOrderStatus(order.id, st.name) },
                                                            shape = RoundedCornerShape(8.dp)
                                                        ) {
                                                            Text(st.labelTr, style = MaterialTheme.typography.labelSmall)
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
                }
            }
        }
    }

    if (showProductDialog) {
        SellerProductDialog(
            existing = editingProduct,
            categories = categories,
            onDismiss = { showProductDialog = false },
            onSave = { title, desc, cat, price, oldPrice, stock, imgKey, freeShip ->
                onSaveProduct(editingProduct?.id, title, desc, cat, price, oldPrice, stock, imgKey, freeShip)
                showProductDialog = false
            }
        )
    }
}

@Composable
private fun SellerStatCard(label: String, value: String, modifier: Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(12.dp), color = EzyOrangeSoft) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = EzyTextSecondary)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = EzyTextPrimary)
        }
    }
}

@Composable
private fun SellerApplicationForm(
    categories: List<Category>,
    onSubmit: (String, String, String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var taxNo by remember { mutableStateOf("") }
    var selectedCat by remember(categories) { mutableStateOf(categories.firstOrNull()?.name ?: "Elektronik") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EzyWhite,
                border = BorderStroke(1.dp, EzyDivider)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("EzyYo'da Mağazanı Aç", style = MaterialTheme.typography.headlineSmall, color = EzyTextPrimary)
                    Text(
                        "Başvurunuz yönetici onayından geçtikten sonra sınırsız ürün ekleyebilir ve satışa başlayabilirsiniz.",
                        style = MaterialTheme.typography.bodySmall,
                        color = EzyTextSecondary
                    )
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Mağaza Adı") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Mağaza Açıklaması") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Şehir") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = taxNo, onValueChange = { taxNo = it }, label = { Text("Vergi Numarası (Opsiyonel)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Text("Ana Kategori", style = MaterialTheme.typography.labelMedium, color = EzyTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories.take(8), key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCat == cat.name,
                                onClick = { selectedCat = cat.name },
                                label = { Text(cat.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EzyOrange,
                                    selectedLabelColor = EzyWhite
                                )
                            )
                        }
                    }
                    Button(
                        onClick = { onSubmit(name, desc, selectedCat, city, taxNo) },
                        enabled = name.length >= 2 && desc.length >= 5 && city.length >= 2,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
                    ) {
                        Text("Satıcı Başvurusu Gönder", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SellerProductDialog(
    existing: Product?,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (String, String, Category, Double, Double, Long, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var desc by remember { mutableStateOf(existing?.description ?: "") }
    var price by remember { mutableStateOf(existing?.price?.toString() ?: "") }
    var oldPrice by remember { mutableStateOf(existing?.oldPrice?.toString() ?: "") }
    var stock by remember { mutableStateOf(existing?.stock?.toString() ?: "10") }
    var freeShip by remember { mutableStateOf(existing?.freeShipping ?: true) }
    var selectedCat by remember {
        mutableStateOf(
            categories.firstOrNull { it.id == existing?.categoryId } ?: categories.first()
        )
    }
    val imageOptions = listOf("img_banner_deals", "img_banner_fashion", "img_banner_home", "img_banner_cosmetics")
    var imageKey by remember { mutableStateOf(existing?.imageKey ?: imageOptions.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EzyWhite,
        title = { Text(if (existing == null) "Yeni Ürün Ekle" else "Ürünü Düzenle") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Ürün Adı") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Açıklama") }, minLines = 2)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Fiyat (TL)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = oldPrice, onValueChange = { oldPrice = it }, label = { Text("Eski Fiyat") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = stock, onValueChange = { stock = it.filter(Char::isDigit) }, label = { Text("Stok Adedi") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCat.id == cat.id,
                                onClick = { selectedCat = cat },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = freeShip, onCheckedChange = { freeShip = it }, colors = CheckboxDefaults.colors(checkedColor = EzyOrange))
                        Text("Ücretsiz Kargo", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Görsel Teması", style = MaterialTheme.typography.labelSmall, color = EzyTextSecondary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(imageOptions) { key ->
                            FilterChip(
                                selected = imageKey == key,
                                onClick = { imageKey = key },
                                label = { Text(key.removePrefix("img_banner_")) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val p = price.toDoubleOrNull() ?: 0.0
                    val op = oldPrice.toDoubleOrNull() ?: p
                    val st = stock.toLongOrNull() ?: 0L
                    onSave(title, desc, selectedCat, p, op, st, imageKey, freeShip)
                },
                enabled = title.length >= 3 && desc.length >= 5 && (price.toDoubleOrNull() ?: 0.0) > 0.0,
                colors = ButtonDefaults.buttonColors(containerColor = EzyOrange, contentColor = EzyWhite)
            ) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}
